import { AbstractControl } from '@angular/forms';

/** Texto de erro de um campo, ou nulo se não há o que mostrar. Só aparece depois que o usuário toca no campo. */
export function mensagemDeErro(controle: AbstractControl): string | null {
  if (!controle.touched || !controle.errors) {
    return null;
  }
  const erros = controle.errors;
  if (erros['servidor']) {
    return String(erros['servidor']);
  }
  if (erros['required']) {
    return 'Campo obrigatório.';
  }
  if (erros['email']) {
    return 'Informe um email válido.';
  }
  if (erros['minlength']) {
    return `Use ao menos ${erros['minlength'].requiredLength} caracteres.`;
  }
  if (erros['maxlength']) {
    return `Use no máximo ${erros['maxlength'].requiredLength} caracteres.`;
  }
  return 'Valor inválido.';
}
