// Pico: o volume quadruplica de uma vez e depois volta ao normal.
// Responde "a API aguenta o salto?" e "ela se recupera depois?".
import { limites, P95, taxaConstante } from './lib/cenarios.js';
import { criarMassa, removerMassa } from './lib/massa.js';
import * as operacoes from './lib/operacoes.js';

// Um cenário por fase, para cada fase ter o próprio p95. Num cenário só, a parte calma
// esconderia a lentidão do pico.
const FASES = [
  { fase: 'antes', rate: 100, segundos: 10, p95: P95.carga },
  { fase: 'pico', rate: 400, segundos: 15, p95: P95.pico },
  { fase: 'depois', rate: 100, segundos: 10, p95: P95.carga }, // recuperou: volta ao limite da carga
];

const scenarios = {};
const thresholds = {};
let inicio = 0;
for (const { fase, rate, segundos, p95 } of FASES) {
  for (const operacao of ['login', 'listarProdutos']) {
    const nome = `${operacao}_${fase}`;
    scenarios[nome] = taxaConstante(operacao, { rate, segundos, inicio });
    Object.assign(thresholds, limites(nome, { rate, segundos, p95 }));
  }
  inicio += segundos;
}

export const options = { scenarios, thresholds };

export const setup = criarMassa;
export const teardown = removerMassa;
export const { login, listarProdutos } = operacoes;
