// Mesma variável dos testes Java, mas com uma trava: carga só contra a própria máquina.
// A ServeRest pública é gratuita e compartilhada; gerar carga nela atrapalharia outras pessoas.
export const BASE_URL = (__ENV.BASE_URL || 'http://localhost:3000').replace(/\/+$/, '');

if (!/^http:\/\/(localhost|127\.0\.0\.1)(:\d+)?$/.test(BASE_URL)) {
  throw new Error(`Teste de carga só roda contra a ServeRest local. BASE_URL recebida: ${BASE_URL}`);
}

/** Tamanho do catálogo. A ServeRest devolve a lista inteira, então ele muda o custo da listagem. */
export const TOTAL_PRODUTOS = 100;
