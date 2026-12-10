# YouTube Downloader — Spring Boot & Vanilla JS

Aplicação web full-stack para download e conversão de vídeos e áudios do YouTube em **MP4** (com seleção de resolução) e **MP3**, construída com **Java**, **Spring Boot** e uma interface responsiva em **HTML, CSS e JavaScript puro**.

O sistema atua como um orquestrador assíncrono sobre as ferramentas de linha de comando **`yt-dlp`** e **`ffmpeg`**, extraindo metadados em tempo real, acompanhando o progresso linha a linha via polling e gerenciando automaticamente o ciclo de vida dos arquivos temporários.

![Preview da Interface](docs/screenshot.png)

---

## Funcionalidades

* **Download de Vídeo e Áudio:** Suporte para **MP4** (com escolha de qualidade: `480p`, `720p`, `1080p` ou `Máxima`) e extração de áudio em **MP3** de alta qualidade.
* **Metadados em Tempo Real:** Consulta automática de **título**, **thumbnail**, **duração** e **tamanho final em MB** antes e depois do processamento.
* **Processamento Assíncrono:** Fila de downloads paralelos gerenciada com `ExecutorService`, `CompletableFuture` e `ConcurrentHashMap`, sem bloquear requisições HTTP.
* **Barra de Progresso ao Vivo:** Leitura em tempo real da saída padrão (`stdout`) dos processos externos com atualização dinâmica no front-end via `fetch` polling.
* **Streaming Direto pelo Navegador:** Entrega do arquivo final via `Resource` e `Content-Disposition` (UTF-8), evitando sobrecarga de memória no cliente.
* **Limpeza Automática de Disco:**
  * `@Scheduled`: Remove tarefas concluídas ou com erro após 15 minutos.
  * `@PostConstruct`: Limpa resíduos de sessões anteriores sempre que a aplicação inicia.
* **Segurança e Validação:** Sanitização de URLs de entrada, isolamento de downloads por diretório único (`UUID`) e tratamento global de exceções (`@RestControllerAdvice`).

---

## Tecnologias Utilizadas

* **Back-end:** Java 21+, Spring Boot (Web, Validation, Scheduling), Lombok, Jackson
* **Front-end:** HTML5, CSS3 (Flexbox / Dark Theme), JavaScript (ES6+ Fetch API)
* **Ferramentas Externas:** `yt-dlp` e `ffmpeg`
* **Build & Deploy:** Maven, Docker & Docker Compose (opcional)

---

## Como Executar

### Opção 1: Execução Local Leve (Recomendado para Desktop)

Esta opção consome menos de 200 MB de disco e roda diretamente no sistema operacional.

1. **Pré-requisitos:**
   * **Java JDK 21** ou superior
   * **`yt-dlp`** e **`ffmpeg`** instalados e disponíveis no `PATH` do sistema:
     ```bash
     # No Windows (via winget):
     winget install yt-dlp ffmpeg

     # No Linux (Ubuntu/Debian):
     sudo apt update && sudo apt install -y ffmpeg python3 curl
     sudo curl -L https://github.com/yt-dlp/yt-dlp/releases/latest/download/yt-dlp -o /usr/local/bin/yt-dlp
     sudo chmod a+rx /usr/local/bin/yt-dlp
     ```

2. **Clone o repositório e inicie o servidor:**
   ```bash
   git clone https://github.com/wellingtonmtm/youtube-downloader.git
   cd youtube-downloader
   ./mvnw spring-boot:run
   ```

3. **Acesse no navegador:**
  ```bash
  http://localhost:8080
  ```

### Opção 2: Execução via Docker (Ambiente Isolado)
Caso prefira subir a aplicação com Java, yt-dlp e ffmpeg já pré-configurados em container:
  ```bash
  docker compose up -d --build
  ```
Acesse http://localhost:8080. Para encerrar o container, execute docker compose down.

## Endpoints da API REST

| Método | Rota | Descrição | Retorno |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/downloads` | Enfileira um novo download (`url`, `format`, `quality`) | `202 Accepted` (JSON da tarefa) |
| `GET` | `/api/downloads/{id}` | Consulta status, progresso (`0-100%`) e metadados da tarefa | `200 OK` / `404 Not Found` |
| `GET` | `/api/downloads/{id}/file` | Faz o download do arquivo gerado (`MP4` ou `MP3`) | `200 OK` (Binary Stream) |

## Exemplo de Requisição (POST /api/downloads)

```json
{
  "url": "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
  "format": "MP4",
  "quality": "P720"
}
```
Valores aceitos para quality: BEST, P1080, P720, P480 (opcional para MP3).


## Estrutura do Projeto
```
src/main/
├── java/com/github/wellingtonmtm/youtubedownloader/
│   ├── cli/          # Executor seguro de processos externos (ProcessBuilder)
│   ├── controller/   # Endpoints REST
│   ├── dto/          # Objetos de transferência (DownloadRequest, VideoMetadata)
│   ├── exception/    # Tratamento global de exceções
│   ├── model/        # Entidades e enums (DownloadTask, MediaFormat, VideoQuality)
│   ├── service/      # Orquestração de fila, limpeza agendada e integração yt-dlp/ffmpeg
│   └── util/         # Parsers de progresso em tempo real e sanitização de URL
└── resources/
    ├── static/       # Front-end (index.html, style.css, app.js)
    └── application.properties
```