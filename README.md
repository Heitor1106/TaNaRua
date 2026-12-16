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
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Google Maps](https://img.shields.io/badge/Google%20Maps-4285F4?style=for-the-badge&logo=googlemaps&logoColor=white)
![Retrofit & OkHttp](https://img.shields.io/badge/Retrofit%20%26%20OkHttp-009688?style=for-the-badge&logo=square&logoColor=white)

* **Linguagem e Interface:** Kotlin com Jetpack Compose (Material 3).
* **Mapas e Localização:** Google Maps SDK for Android e Google Play Services Location (GPS / Geocoder).
* **Comunicação HTTP:** Retrofit e OkHttp com interceptador de autenticação JWT.

### Back-end (`tanarua-api`)
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

* **Framework e Linguagem:** Java com Spring Boot e gerenciamento de dependências via Maven.
* **Segurança:** Spring Security com autenticação stateless via JSON Web Token (JWT).
* **Persistência:** Spring Data JPA / Hibernate.

### Banco de Dados
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Supabase](https://img.shields.io/badge/Supabase-3ECF8E?style=for-the-badge&logo=supabase&logoColor=white)

* **SGBD em Nuvem:** PostgreSQL hospedado no Supabase com políticas de isolamento de acesso (*Row Level Security* — RLS).



---

## Equipe

| Integrante | Função |
| :--- | :--- |
| **Brenda Rafaely** | Documentação |
| **Daniel Oliveira** | Desenvolvedor Front-End |
| **Dheferson Silva** | Design e Prototipação de Telas |
| **Heitor da Silva** | Desenvolvedor Back-End, Modelagem de banco de dados |
| **José Carlos** | Documentação |
| **Leonardo Vieira** | Design e Prototipação de Telas |
| **Marcos Victor** | Documentação |
| **Yasmim Victória** | Documentação |
