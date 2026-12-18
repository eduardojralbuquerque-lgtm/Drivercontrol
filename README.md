# DriverControl — MVP 1.0

Primeira versão PWA para registrar ganhos, despesas, horas e quilômetros de motoristas e entregadores.

## Como testar
Abra `index.html` no navegador para testar a calculadora. Para instalar como PWA, publique os arquivos em um endereço HTTPS (por exemplo, Cloudflare Pages ou GitHub Pages) e use "Adicionar à tela inicial" no navegador compatível.

## Arquivos
- index.html: aplicativo
- manifest.webmanifest: configuração de instalação
- sw.js: cache/offline básico
- icon.svg: ícone

## Limitações importantes desta versão
- Os registros ficam apenas no armazenamento local do navegador/aparelho.
- Não há login, sincronização entre aparelhos nem backup em nuvem.
- Não há integração automática com Uber, 99 ou plataformas de entrega.
- O lucro é calculado com base nos valores que o usuário informa.
- Antes de vender, testar em aparelhos reais, validar cálculos, acessibilidade, segurança, política de privacidade e fluxo de backup.

## Próxima etapa
Validar com 3 a 5 motoristas reais antes de desenvolver contas, sincronização e pagamentos.
