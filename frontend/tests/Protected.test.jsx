import { render,screen } from '@testing-library/react';
import { it,expect,vi } from 'vitest';
import { Protected } from '../src/App.jsx';
import { useAuth } from '../src/auth/AuthProvider.jsx';
vi.mock('../src/auth/AuthProvider.jsx',()=>({useAuth:vi.fn(),AuthProvider:({children})=>children}));
vi.mock('../src/pages/Directory.jsx',()=>({default:()=>null}));
it('protects anonymous access',()=>{useAuth.mockReturnValue({status:'anonymous',signIn:vi.fn()});render(<Protected><p>Private directory</p></Protected>);expect(screen.getByRole('button',{name:'Continue with Google'})).toBeInTheDocument();expect(screen.queryByText('Private directory')).not.toBeInTheDocument();});
it('shows forbidden account',()=>{useAuth.mockReturnValue({status:'forbidden',signOut:vi.fn()});render(<Protected><p>Private directory</p></Protected>);expect(screen.getByText('Access not permitted')).toBeInTheDocument();expect(screen.queryByText('Private directory')).not.toBeInTheDocument();});
it('renders protected content only for ready user',()=>{useAuth.mockReturnValue({status:'ready',user:{name:'Demo',email:'demo@example.org',role:'NORMAL_USER'},signOut:vi.fn()});render(<Protected><p>Private directory</p></Protected>);expect(screen.getByText('Private directory')).toBeInTheDocument();});
