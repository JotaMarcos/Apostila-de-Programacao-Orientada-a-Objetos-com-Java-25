-- Um banco por serviço: o serviço de otimização não acessa as tabelas do monólito.
CREATE USER otimizacao WITH PASSWORD 'otimizacao';
CREATE DATABASE otimizacao OWNER otimizacao;
