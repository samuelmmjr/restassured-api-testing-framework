import http from 'k6/http';
import { check } from 'k6';
import { BASE_URL, TOTAL_PRODUTOS } from './config.js';

export function login({ credenciais }) {
  const resposta = http.post(`${BASE_URL}/login`, JSON.stringify(credenciais), {
    headers: { 'Content-Type': 'application/json' },
  });
  check(resposta, {
    'login devolve 200 e token Bearer': (r) => r.status === 200 && r.json('authorization').startsWith('Bearer '),
  });
}

export function listarProdutos() {
  const resposta = http.get(`${BASE_URL}/produtos`);
  check(resposta, {
    'listagem devolve 200 e o catálogo inteiro': (r) => r.status === 200 && r.json('quantidade') >= TOTAL_PRODUTOS,
  });
}
