import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ROTULO_PERFIL } from './core/auth/sessao';
import { SessaoService } from './core/auth/sessao.service';
import { Notificacoes } from './core/notificacao/notificacoes';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Notificacoes],
  templateUrl: './app.html',
})
export class App {
  protected readonly sessao = inject(SessaoService);
  private readonly roteador = inject(Router);
  protected readonly rotuloPerfil = ROTULO_PERFIL;

  protected sair(): void {
    this.sessao.sair();
    void this.roteador.navigateByUrl('/login');
  }
}
