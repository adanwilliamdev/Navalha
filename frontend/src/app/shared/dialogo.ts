/** Janela de confirmação/entrada no visual do app. Devolve null se a pessoa cancelar. */
export function dialogo(titulo: string, campos: string[] = []): Promise<string[] | null> {
  const d = document.createElement('dialog');
  d.className = 'card';
  d.innerHTML = '<form method="dialog"><h2></h2><div></div><div class="form-acoes"><button class="primario" value="ok">Confirmar</button><button value="nao" formnovalidate>Voltar</button></div></form>';
  d.querySelector('h2')!.textContent = titulo;
  const inputs = campos.map(rotulo => {
    const label = document.createElement('label');
    label.className = 'campo';
    label.textContent = rotulo;
    const input = document.createElement('input');
    input.inputMode = 'decimal';
    label.append(input);
    d.querySelector('form > div')!.append(label);
    return input;
  });
  document.body.append(d);
  d.showModal();
  return new Promise(ok => d.addEventListener('close', () => {
    ok(d.returnValue === 'ok' ? inputs.map(i => i.value.trim()) : null);
    d.remove();
  }));
}
