import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  Chamado,
  ChamadoResumo,
  CorrecaoDeClassificacao,
  FiltroDeChamados,   NovoChamado,
  Pagina,
  StatusChamado,
} from './chamado.model';

const URL_CHAMADOS = '/chamados';

/** Só HTTP. As telas não conhecem URLs nem parâmetros. */
@Injectable({ providedIn: 'root' })
export class ChamadosApi {
  private readonly http = inject(HttpClient);

  listar(filtro: FiltroDeChamados): Observable<Pagina<ChamadoResumo>> {
    let params = new HttpParams().set('page', filtro.page).set('size', filtro.size);
    if (filtro.status) {
      params = params.set('status', filtro.status);
    }
    return this.http.get<Pagina<ChamadoResumo>>(URL_CHAMADOS, { params });
  }

  detalhar(id: number): Observable<Chamado> {
    return this.http.get<Chamado>(`${URL_CHAMADOS}/${id}`);
  }

  abrir(chamado: NovoChamado): Observable<Chamado> {
    return this.http.post<Chamado>(URL_CHAMADOS, chamado);
  }

  mudarStatus(id: number, status: StatusChamado): Observable<Chamado> {
    return this.http.patch<Chamado>(`${URL_CHAMADOS}/${id}/status`, { status });
  }

  corrigirClassificacao(id: number, correcao: CorrecaoDeClassificacao): Observable<Chamado> {
    return this.http.patch<Chamado>(`${URL_CHAMADOS}/${id}/classificacao`, correcao);
  }

  resumir(id: number): Observable<Chamado> {
    return this.http.post<Chamado>(`${URL_CHAMADOS}/${id}/resumo`, null);
  }
}
