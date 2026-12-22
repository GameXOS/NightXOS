export async function confirmSession(accounts,auth,email,code){
 await accounts.confirm(email,code);
 const session=await auth.getSession();if(session.error)throw session.error;
 if(!session.data?.session)return 'login';
 const user=await auth.getUser();if(user.error)throw user.error;
 if(!user.data?.user||user.data.user.id!==session.data.session.user.id)throw Error('Session could not be verified');
 const assurance=await auth.mfa.getAuthenticatorAssuranceLevel();if(assurance.error)throw assurance.error;
 return assurance.data.currentLevel==='aal2'?'ready':'mfa';
}
