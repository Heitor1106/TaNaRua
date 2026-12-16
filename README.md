# 📍 Tá na Rua — Gestão Urbana e Sustentabilidade

## Sobre o Projeto
O **Tá na Rua** é uma solução mobile full-stack voltada para zeladoria urbana colaborativa e transparência na gestão pública. A plataforma conecta diretamente o cidadão aos órgãos responsáveis pela manutenção da cidade, permitindo registrar problemas de infraestrutura urbana com evidências visuais, localização geográfica precisa e acompanhamento em tempo real por meio de protocolo individual.

---

## Problema e Proposta de Valor
* **O Problema:** Canais tradicionais de atendimento urbano (como centrais telefônicas ou portais burocráticos) costumam exigir processos longos, dificultam o envio de evidências do local exato e raramente oferecem retorno transparente sobre o andamento da solicitação — gerando frustração e abandono por parte da população.
* **Nossa Proposta de Valor:** Simplificar o relato cidadão em poucos toques diretamente pelo celular, entregando aos órgãos públicos demandas já triadas por categoria, nível de gravidade, coordenadas GPS e registro fotográfico, enquanto garante ao morador visibilidade clara de cada etapa de atendimento.

---

## Funcionalidades Principais
* **Autenticação Segura e Conformidade com a LGPD:** Cadastro e login com validação de dados, senhas criptografadas, autenticação stateless via tokens **JWT**, aceite obrigatório dos Termos de Uso e Privacidade no cadastro e isolamento estrito dos dados por usuário autenticado.
* **Registro Geolocalizado de Ocorrências:** Seleção intuitiva da categoria do problema (*Lixo, Buraco, Falta de água, Falta de energia, Iluminação pública e Outros*), definição de gravidade (`BAIXA`, `MEDIA`, `ALTA`), captura automática de coordenadas GPS com conversão para endereço e anexo de foto diretamente do dispositivo.
* **Mapa Interativo e Gestão de Protocolos:** Visualização espacial das ocorrências registradas no Google Maps, geração automática de protocolo único, identificação do órgão responsável e linha do tempo completa com o histórico de atualização de status.
* **Experiência Mobile Responsiva:** Interface nativa construída em Material Design 3 com navegação fluida entre tela inicial, lista de ocorrências do cidadão, mapa completo, perfil e informações institucionais.

---

## Tecnologias Utilizadas

### Aplicativo Mobile (`TaNaRua`)
* **Linguagem:** Kotlin
* **Interface:** Jetpack Compose (Material 3)
* **Mapas e Localização:** Google Maps SDK for Android e Google Play Services Location (GPS / Geocoder)
* **Comunicação HTTP:** Retrofit e OkHttp (com interceptador de token JWT)

### Back-end (`tanarua-api`)
* **Linguagem e Framework:** Java e Spring Boot
* **Segurança:** Spring Security com autenticação baseada em JWT (JSON Web Token)
* **Persistência de Dados:** Spring Data JPA / Hibernate
* **Build e Dependências:** Maven

### Banco de Dados
* **SGBD:** PostgreSQL em nuvem (Supabase) com políticas de isolamento de acesso (Row Level Security — RLS)
