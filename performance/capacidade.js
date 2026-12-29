// Descobre até onde a API aguenta: sobe a taxa em degraus e mostra o p95 de cada um.
// Não roda no CI e não aprova nem reprova nada. Serve para escolher a taxa de carga.js e pico.js.
import { criarMassa, removerMassa } from './lib/massa.js';
import * as operacoes from './lib/operacoes.js';

const DEGRAUS = (__ENV.DEGRAUS || '25,50,100,200,300,400').split(',').map(Number); // req/s por operação
const DURACAO = 10;

const scenarios = {};
const thresholds = {};
DEGRAUS.forEach((taxa, i) => {
  for (const operacao of ['login', 'listarProdutos']) {
    const nome = `${operacao}_${taxa}`;
    scenarios[nome] = {
      executor: 'constant-arrival-rate',
      exec: operacao,
      rate: taxa,
      duration: `${DURACAO}s`,
      startTime: `${i * (DURACAO + 2)}s`,
      preAllocatedVUs: 50,
      maxVUs: 500,
      gracefulStop: '2s',
    };
    // O k6 só mostra uma métrica por cenário se houver um limite nela; estes nunca reprovam.
    thresholds[`http_req_duration{scenario:${nome}}`] = ['p(95)>=0'];
    thresholds[`dropped_iterations{scenario:${nome}}`] = ['count>=0'];
  }
});

export const options = { scenarios, thresholds, summaryTrendStats: ['med', 'p(95)', 'p(99)', 'max'] };

export const setup = criarMassa;
export const teardown = removerMassa;
export const { login, listarProdutos } = operacoes;
