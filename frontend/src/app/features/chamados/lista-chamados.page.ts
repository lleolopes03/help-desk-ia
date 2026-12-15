import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ErroApi } from '../../core/http/erro-api';
import {
  ChamadoResumo,
  Pagina,
  ROTULO_CATEGORIA,
  ROTULO_STATUS,
  ROTULO_URGENCIA,
  StatusChamado,
  opcoes,
} from './chamado.model';
import { ChamadosApi } from './chamados.api';
import { StatusBadge } from './status-badge';

const TAMANHO_DA_PAGINA = 10;

@Component({
  selector: 'app-lista-chamados',
  imports: [RouterLink, DatePipe, StatusBadge],
  templateUrl: './lista-chamados.page.html',
})
export class ListaChamadosPage implements OnInit {
  private readonly api = inject(ChamadosApi);

  protected readonly pagina = signal<Pagina<ChamadoResumo> | null>(null);
  protected readonly carregando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly filtro = signal<StatusChamado | ''>('');
  protected readonly indice = signal(0);

  protected readonly statusOpcoes = opcoes(ROTULO_STATUS);
  protected readonly rotuloCategoria = ROTULO_CATEGORIA;
  protected readonly rotuloUrgencia = ROTULO_URGENCIA;

  protected readonly temAnterior = computed(() => this.indice() > 0);
  protected readonly temProxima = computed(() => {
    const pagina = this.pagina();
    return pagina !== null && this.indice() + 1 < pagina.totalPaginas;
  });

  ngOnInit(): void {
    this.carregar();
  }

  protected filtrar(valor: string): void {
    this.filtro.set(valor as StatusChamado | '');
    this.indice.set(0);
    this.carregar();
  }

  protected irParaPagina(indice: number): void {
    this.indice.set(indice);
    this.carregar();
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);
    const status = this.filtro();
    this.api.listar({ status: status === '' ? undefined : status, page: this.indice(), size: TAMANHO_DA_PAGINA }).subscribe({
      next: (pagina) => {
        this.pagina.set(pagina);
        this.carregando.set(false);
      },
      error: (erro: ErroApi) => {
        this.erro.set(erro.message);
        this.carregando.set(false);
      },
    });
  }
}
