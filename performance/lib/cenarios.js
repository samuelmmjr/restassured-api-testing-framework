/** p95 máximo em ms, cobrado de cada operação em separado. O README explica de onde saiu cada número. */
export const P95 = { carga: 10, pico: 20 };

const ERRO_MAXIMO = 0.01;

/**
 * Limites de um cenário de taxa constante. Se um deles estourar, o k6 sai com código 99
 * e o job falha.
 */
export function limites(nome, { rate, segundos, p95 }) {
  return {
    [`http_req_duration{scenario:${nome}}`]: [`p(95)<${p95}`],
    [`http_req_failed{scenario:${nome}}`]: [`rate<${ERRO_MAXIMO}`],
    // Pega a resposta 200 com corpo errado, que http_req_failed não enxerga.
    [`checks{scenario:${nome}}`]: [`rate>${1 - ERRO_MAXIMO}`],
    // Requisição que o k6 deixou de enviar por falta de VU livre: a API não acompanhou a taxa.
    [`dropped_iterations{scenario:${nome}}`]: [`count<${rate * segundos * ERRO_MAXIMO}`],
  };
}

/** Taxa constante (modelo aberto): API lenta não reduz a carga, como reduziria com VUs fixos. */
export function taxaConstante(operacao, { rate, segundos, inicio = 0 }) {
  return {
    executor: 'constant-arrival-rate',
    exec: operacao,
    rate,
    duration: `${segundos}s`,
    startTime: `${inicio}s`,
    preAllocatedVUs: 100,
    maxVUs: 300,
    gracefulStop: '5s',
  };
}
