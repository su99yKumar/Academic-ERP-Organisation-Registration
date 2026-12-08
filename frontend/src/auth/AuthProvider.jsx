import { createContext,useContext,useEffect,useState } from 'react';
import { api } from '../services/api.js';
const AuthContext=createContext(null);
const apiBase=(import.meta.env.VITE_API_URL || 'http://localhost:8080/api').replace(/\/$/,'');
export function AuthProvider({children}){
  const [state,setState]=useState({status:'loading'});
  useEffect(()=>{
    let active=true;
    const set=value=>{if(active)setState(value);};
    const expired=()=>set({status:'anonymous',message:'Session ended. Please sign in again.'});
    window.addEventListener('erp-session-expired',expired);
    const failed=new URLSearchParams(window.location.search).has('login_error');
    if(failed)window.history.replaceState(null,'',window.location.pathname);
    api.me().then(user=>{
      if(!['ADMIN','NORMAL_USER'].includes(user.role)||typeof user.email!=='string')throw new Error('Unexpected account response.');
      set({status:'ready',user});
    }).catch(e=>set({status:e.status===403?'forbidden':e.status===401?'anonymous':'error',message:failed?'Google sign-in failed or was cancelled. Please try again.':e.status===401?undefined:e.message}));
    return()=>{active=false;window.removeEventListener('erp-session-expired',expired);};
  },[]);
  function signIn(){window.location.assign(`${apiBase.replace(/\/api$/,'')}/oauth2/authorization/google`);}
  async function signOut(){
    try{await api.logout();setState({status:'anonymous'});}
    catch(e){setState({status:'error',message:`Sign-out could not be confirmed: ${e.message}`});}
  }
  return <AuthContext.Provider value={{...state,signIn,signOut}}>{children}</AuthContext.Provider>;
}
export const useAuth=()=>useContext(AuthContext);
