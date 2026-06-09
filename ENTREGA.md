# Resumo para entrega

## Tema

App multiplataforma com geolocalizacao em KMP.

## O que o app faz

O app pede permissao para acessar a localizacao do usuario e mostra latitude e longitude atuais.

## Camadas usadas

- `domain`: modelo `Coordinates` e contrato `LocationRepository`.
- `presentation`: tela feita com Compose Multiplatform.
- `data`: ligacao entre a tela e as implementacoes nativas.
- `androidMain`: localizacao usando `LocationManager`.
- `iosMain`: localizacao usando `CoreLocation`.

## Decisao tecnica

Foi usada uma solucao com `expect/actual`, pois o enunciado permitia usar alternativas ao MOKO Geo.
