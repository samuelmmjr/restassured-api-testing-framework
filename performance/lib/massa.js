import http from 'k6/http';
import { fail } from 'k6';
import { BASE_URL, TOTAL_PRODUTOS } from './config.js';

const JSON_HEADERS = { 'Content-Type': 'application/json' };

function enviar(metodo, rota, corpo, headers, statusEsperado) {
  const resposta = http.request(metodo, `${BASE_URL}${rota}`, corpo && JSON.stringify(corpo), { headers });
  if (resposta.status !== statusEsperado) {
    fail(`${metodo} ${rota} devolveu ${resposta.status}: ${resposta.body || resposta.error}`);
  }
  return resposta;
}

/** Cria um administrador e o catálogo. Roda uma vez, antes da carga, e fica fora dos limites. */
export function criarMassa() {
  const execucao = `${Date.now()}`;
  const credenciais = { email: `perf.${execucao}@teste.com.br`, password: 'teste' };

  const usuario = { nome: 'Usuário de performance', ...credenciais, administrador: 'true' };
  const idUsuario = enviar('POST', '/usuarios', usuario, JSON_HEADERS, 201).json('_id');
  const token = enviar('POST', '/login', credenciais, JSON_HEADERS, 200).json('authorization');

  const headers = { ...JSON_HEADERS, Authorization: token };
  const idsProdutos = [];
  for (let i = 1; i <= TOTAL_PRODUTOS; i++) {
    const produto = { nome: `Produto ${execucao}-${i}`, preco: 100 + i, descricao: 'Massa de performance', quantidade: 10 };
    idsProdutos.push(enviar('POST', '/produtos', produto, headers, 201).json('_id'));
  }

  return { credenciais, idUsuario, idsProdutos, headers };
}

/** Remove o que foi criado, para a próxima execução medir um catálogo do mesmo tamanho. */
export function removerMassa({ idUsuario, idsProdutos, headers }) {
  idsProdutos.forEach((id) => enviar('DELETE', `/produtos/${id}`, null, headers, 200));
  enviar('DELETE', `/usuarios/${idUsuario}`, null, headers, 200);
}
