const base=(import.meta.env.VITE_API_URL || 'http://localhost:8080/api').replace(/\/$/,'');
export class ApiError extends Error {
  constructor(message,status=0,fieldErrors={}){super(message);this.status=status;this.fieldErrors=fieldErrors;}
}
export async function request(path, {method='GET',body,signal}={}){
  const controller=new AbortController();
  const abort=()=>controller.abort();
  if(signal?.aborted) abort(); else signal?.addEventListener('abort',abort,{once:true});
  const timer=setTimeout(abort,12000);
  try{
    const headers=body!==undefined?{'Content-Type':'application/json'}:{};
    if(!['GET','HEAD','OPTIONS'].includes(method)){
      const csrfResponse=await fetch(`${base}/csrf`,{credentials:'include',signal:controller.signal,cache:'no-store'});
      if(!csrfResponse.ok)throw new ApiError('Unable to obtain security token.',csrfResponse.status);
      const csrf=await csrfResponse.json();
      if(csrf.headerName!=='X-CSRF-TOKEN'||typeof csrf.token!=='string')throw new ApiError('Unexpected security token response.');
      headers[csrf.headerName]=csrf.token;
    }
    const response=await fetch(`${base}${path}`,{method,headers,body:body===undefined?undefined:JSON.stringify(body),signal:controller.signal,credentials:'include',cache:'no-store'});
    if(response.status===204)return null;
    const data=await response.json().catch(()=>null);
    if(!response.ok){if(response.status===401)window.dispatchEvent(new Event('erp-session-expired'));throw new ApiError(data?.message || `Request failed (${response.status}).`,response.status,data?.fieldErrors || {});}
    if(!data || typeof data!=='object')throw new ApiError('Unexpected server response.');
    return data;
  }catch(error){
    if(error instanceof ApiError)throw error;
    if(signal?.aborted)throw new ApiError('Request cancelled.');
    if(controller.signal.aborted)throw new ApiError('Request timed out. Refresh before retrying a change.');
    throw new ApiError('Cannot reach the server. Check the backend and network connection.');
  }finally{clearTimeout(timer);signal?.removeEventListener('abort',abort);}
}
export const api={logout:()=>request('/logout',{method:'POST'}),me:()=>request('/me'),list:(q,page,signal)=>request(`/organisations?${new URLSearchParams({q,page:String(page),size:'10'})}`,{signal}),get:id=>request(`/organisations/${id}`),create:body=>request('/organisations',{method:'POST',body}),update:(id,body)=>request(`/organisations/${id}`,{method:'PUT',body}),remove:(id,version)=>request(`/organisations/${id}?version=${version}`,{method:'DELETE'})};
