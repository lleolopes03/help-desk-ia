import { Routes } from '@angular/router';
import { autenticadoGuard, perfilGuard, visitanteGuard } from './core/guards/guards';

/** Telas carregadas sob demanda (loadComponent): cada uma vira um pedaço separado no build. */
export const routes: Routes = [
  {
    path: 'login',
    canActivate: [visitanteGuard],
    loadComponent: () => import('./features/auth/login.page').then((m) => m.LoginPage),
  },
  {
    path: 'cadastro',
    canActivate: [visitanteGuard],
    loadComponent: () => import('./features/auth/cadastro.page').then((m) => m.CadastroPage),
  },
  {
    path: 'chamados',
    canActivate: [autenticadoGuard],
    children: [
      {
        path: '',
        loadComponent: () => import('./features/chamados/lista-chamados.page').then((m) => m.ListaChamadosPage),
      },
      // 'novo' vem antes de ':id', senão "novo" seria lido como um id.
      {
        path: 'novo',
        loadComponent: () => import('./features/chamados/novo-chamado.page').then((m) => m.NovoChamadoPage),
      },
      {
        path: ':id',
        loadComponent: () => import('./features/chamados/detalhe-chamado.page').then((m) => m.DetalheChamadoPage),
      },
    ],
  },
  {
    path: 'usuarios/novo',
    canActivate: [perfilGuard('ADMIN')],
    loadComponent: () => import('./features/usuarios/novo-usuario.page').then((m) => m.NovoUsuarioPage),
  },
  { path: '', pathMatch: 'full', redirectTo: 'chamados' },
  { path: '**', redirectTo: 'chamados' },
];
