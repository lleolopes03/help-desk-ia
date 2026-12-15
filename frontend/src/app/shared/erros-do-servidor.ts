import { FormGroup } from '@angular/forms';
import { ErroApi } from '../core/http/erro-api';

/** Leva os erros por campo devolvidos pelo backend (400) para os controles do formulário. */
export function aplicarErrosDoServidor(formulario: FormGroup, erro: ErroApi): void {
  for (const [campo, mensagem] of Object.entries(erro.campos)) {
    const controle = formulario.get(campo);
    controle?.setErrors({ servidor: mensagem });
    controle?.markAsTouched();
  }
}
