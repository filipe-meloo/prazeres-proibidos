# Relatório Projeto CMU

## 1. Introdução

Este relatório descreve o desenvolvimento de uma aplicação Android em Kotlin para avaliação de restaurantes, como parte do trabalho prático da unidade curricular **Computação Móvel e Ubíqua**. A aplicação permite aos utilizadores ver restaurantes próximos, visualizar informações detalhadas e realizar avaliações com base em critérios como pontuação e reviews.

O objetivo principal foi implementar uma aplicação funcional que atendesse aos requisitos obrigatórios definidos no enunciado, utilizando boas práticas de desenvolvimento e ferramentas como **Android Studio**, **Room**, **Firebase** e **Retrofit**.

---

## 2. Funcionalidades Implementadas

A aplicação desenvolvida possui as seguintes funcionalidades principais:

### 2.1 Listagem de Restaurantes Próximos

- Utilização da API do Google Places para obter informações sobre restaurantes próximos da localização do utilizador.
- Exibe de uma lista de restaurantes com:
    - Nome;
    - Endereço;
    - Distância do utilizador;
    - Classificação média (rating);
    - Lista de Avaliações

### 2.2. Avaliação de Restaurantes

- Os utilizadores podem avaliar restaurantes com:
  - Pontuação de 1 a 5 estrelas;
  - Comentários de texto.
  
- As avaliações são armazenadas localmente utilizando **Room** e na base de dados online **Firebase Firestore**. São também exibidas no perfil do utilizador. Associadas ao restaurante correspondente.

### 2.3 Visualização de Restaurantes num Componente Mapa

- Os utilizadores podem selecionar a opção mapa para conseguir ver os restauranes perto de si.

### 2.4 Criação do AppScaffold com ModalNavigationDrawer

- Foi criado um AppScaffold para conseguir responder aos requisitos do enunciado e da aplicação em si. Este AppScaffold foi utilizado para controllar navegação com um NavHost e fiz uso do ModalNavigationDrawer para conseguir definir uma inferface uniforme com um menu lateral com várias opções

### 2.5 Internacionalização

- Neste momento a aplicação conta com 2 idiomas disponíveis: Inglês e Português
  - A UI para troca de idiomas encontra-se mal feita
  - A troca de idiomas só ocorre quando o utilizador troca de página

### 2.6 Autenticação

- Com recurso ao Firebase Authentication, foi simples e intuitivo de implementar a autenticação na mesma utilizando o Firebase. O método de login é simples, incluindo apenas email e password.

## 3. Requisitos Não Cumpridos

Apesar do progresso realizado, alguns requisitos obrigatórios não foram implementados devido a limitações / má gestão de tempo ou complexidade técnica:

- **Uso de notificações**: Tentei implementar Geofence para lidar com o envio de notificações caso o utilizador esteja perto de um restaurante, mas encontrei problemas.
- - **Imagens locais e privadas**: Não foi implementada a funcionalidade de upload de fotos pelos utilizadores.
- **Sensores (GPS)**: Embora a localização seja utilizada, não explorei sensores adicionais para otimização de bateria.

---

## 4. Desafios Enfrentados

Durante o desenvolvimento, foram enfrentados os seguintes desafios:

- **Integração com a API do Google Places**: A configuração inicial da API e o tratamento de respostas JSON exigiram um esforço significativo.
- **Má Gestão de tempo**: A implementação de todos os requisitos obrigatórios foi limitada para o tempo disponível, de acordo com a minha gestão.

---

## 5. Estrutura do Código

A aplicação foi desenvolvida com uma estrutura modular, separando as responsabilidades em diferentes pacotes. Abaixo está a descrição da estrutura:

### 5.1. Pacote `data`
- **`models`**: Contém os modelos de dados principais, como `Restaurant` e `Review`.
- **`remote`**: Contém a configuração do cliente Retrofit e a interface para comunicação com a API do Google Places.
- **`repository`**: Contém os repositórios responsáveis por interagir com a base de dados local e Firebase com a API remota.
- **`AppDatabase`**: Configuração da base de dados local utilizando Room.

### 5.2. Pacote `ui`
- **`auth`**: Contém os ecrãs de autenticação, como `SignInScreen` e `SignUpScreen`.
- **`restaurants`**: Contém os ecrãs relacionados a restaurantes, como `RestaurantCard`, `RestaurantDetailScreen` e `RestaurantMapScreen`.
- **`user`**: Contém os ecrãs relacionados ao utilizador, como `ProfileScreen` e `ReviewScreen`.

### 5.3. Pacote `utils`
- Contém classes auxiliares e serviços, como `LocationService.kt`, `GeofencingManager.kt`, `GeofenceBroadcastReceiver.kt`,`AppConfig.kt` .

### 5.4. Pacote `viewmodel`
- Contém os ViewModels utilizados para gerir o estado da aplicação e a interação entre a UI e os repositórios.

---

## 6. Conclusão & Desenvolvimentos Futuros

Apesar da minha implementação não ter sido a melhor, foi um projeto que me cativou um bocadinho a aprender mais sobre o Jetpack Compose e as aplicações Android. Com algumas limitações, o projeto demonstra o uso de boas práticas de desenvolvimento em Kotlin e Android, com potencial para expansão e melhorias futuras. 
Enfrentei algumas dificuldades que tive gosto em perceber e ultrapassar. Para desenvolvimento futuro seria terminar os últimos detalhes e fazer com que cumprisse os requisitos na totalidade.

**Filipe Melo, 8210187**