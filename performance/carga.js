// Carga: o volume esperado, constante. Responde "a API continua rápida no dia a dia?".
import { limites, P95, taxaConstante } from './lib/cenarios.js';
import { criarMassa, removerMassa } from './lib/massa.js';
import * as operacoes from './lib/operacoes.js';

const TAXA = 100; // req/s em cada operação
const SEGUNDOS = Number(__ENV.SEGUNDOS || 30);

const scenarios = {};
const thresholds = {};
for (const operacao of ['login', 'listarProdutos']) {
  const cenario = { rate: TAXA, segundos: SEGUNDOS };
  scenarios[operacao] = taxaConstante(operacao, cenario);
  Object.assign(thresholds, limites(operacao, { ...cenario, p95: P95.carga }));
}

export const options = { scenarios, thresholds };

export const setup = criarMassa;
export const teardown = removerMassa;
export const { login, listarProdutos } = operacoes;
