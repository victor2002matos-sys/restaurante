# OHMELETE — correções desta versão

## Implementado

- Catálogo complementar idempotente com 33 pratos novos (45 no total quando o banco parte dos 12 pratos originais), distribuídos entre entradas, principais, sobremesas e bebidas.
- Classificação de ingredientes existentes preenchida apenas nos campos nulos e somente para composições simples conhecidas; classificações já informadas pelo gerente são preservadas.
- Contagem de resultados no cardápio e indicação de revisão de alergênicos na listagem administrativa de pratos.

- Ingredientes com classificação tri-state (`true`, `false`, `null/desconhecido`) para dieta e alergênicos.
- Migração PostgreSQL única: preserva valores `true`, transforma os antigos `false` não verificados em `NULL`, converte senhas legadas em texto puro para BCrypt e registra a versão aplicada.
- Campo separado para moluscos; 12 filtros no controller e no cardápio.
- Pratos sem ingredientes, com composição desconhecida ou risco de contaminação cruzada não são anunciados como livres de alergênicos.
- Administração de ingredientes com tela de edição e seleção de estado para cada classificação.
- Administração de pratos com campo de imagem local, risco de contaminação cruzada e observações sobre alergênicos.
- Busca por nome/descrição e exclusão de ingredientes mantidas; filtros combinados com AND.
- Preferências alimentares do cliente aplicadas automaticamente quando a opção do perfil está ativa, com possibilidade de desativação temporária no envio manual dos filtros.
- HomeController agora fornece pratos em destaque e preços; imagem principal local e fallback SVG para pratos sem foto.
- Navbar e estilos globais harmonizados com verde-floresta, creme e dourado.
- Expressões de internacionalização corrigidas nos templates revisados e chaves adicionadas em português/inglês.
- Rotas de cadastro, recuperação, avaliação pública e imagens liberadas; avaliação por funcionário bloqueada no serviço.
- Campo de e-mail separado do telefone e recuperação de senha configurável por variáveis de ambiente SMTP.
- Senhas dos clientes de demonstração agora são armazenadas com BCrypt.

## Atenção antes de usar

1. Faça backup do banco PostgreSQL antes da primeira inicialização desta versão.
2. A migração converte antigos `false` sem comprovação para `NULL` (desconhecido) uma única vez.
3. Entre como gerente e revise todos os ingredientes com base em fichas técnicas confiáveis.
4. Revise o risco de contaminação cruzada de cada prato.
5. Configure SMTP e cadastre e-mails válidos para habilitar a recuperação de senha real.
6. Não use as classificações como garantia clínica até que o restaurante valide ingredientes, fornecedores, preparo e contaminação cruzada.

## Não realizado nesta entrega

- A cozinha ainda precisa confirmar individualmente o risco de contaminação cruzada de cada prato. Os filtros de alergênicos permanecem conservadores até essa confirmação.
- Ingredientes compostos ou com composição variável permanecem como desconhecidos quando não há ficha técnica suficiente.

- Não foram executados testes automatizados.
- Não foi iniciado o servidor Spring Boot.
- Não foi aberto navegador nem realizado teste visual automatizado.
- Não foi configurado um provedor SMTP real, pois as credenciais precisam ser fornecidas pelo responsável pelo sistema.
- As fotografias individuais de cada prato não foram criadas; há uma imagem principal e uma ilustração local de fallback.
