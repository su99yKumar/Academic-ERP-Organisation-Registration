import Keycloak from 'keycloak-js';
export const home = `${window.location.origin}/`;
export const keycloak = new Keycloak({url:import.meta.env.VITE_OIDC_URL || 'http://localhost:8180', realm:import.meta.env.VITE_OIDC_REALM || 'academic-erp', clientId:import.meta.env.VITE_OIDC_CLIENT_ID || 'erp-web'});
let initPromise;
export function initialize(){
  return initPromise ??= keycloak.init({onLoad:'check-sso',pkceMethod:'S256',checkLoginIframe:false,redirectUri:home,scope:'openid profile email',flow:'standard',responseMode:'fragment'});
}
let refreshing;
export async function getToken(){
  if(!keycloak.authenticated) throw new Error('Your session has ended. Sign in again.');
  try {
    if(!refreshing) refreshing=keycloak.updateToken(30).finally(()=>{refreshing=null;});
    await refreshing;
    if(!keycloak.token)throw new Error('No access token');
    return keycloak.token;
  }catch{keycloak.clearToken();throw new Error('Your session could not be renewed. Sign in again.');}
}
export function login(){return keycloak.login({idpHint:'google',redirectUri:home});}
export function logout(){return keycloak.logout({redirectUri:home});}
