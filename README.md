# Rostro

App Android de reconhecimento facial **100% local**. Detecta o rosto (MediaPipe BlazeFace), gera o
vetor (rede ONNX rodando no aparelho) e compara com os cadastros guardados num **SQLite** do próprio
aparelho. Não tem login, servidor, API nem permissão de internet.

## Telas

| Tela | O que faz |
|---|---|
| **Início (hub)** | Números do dia, últimas leituras, status do modelo e atalhos. Importa o `.onnx`. |
| **Reconhecer** | Câmera ao vivo; identifica quem está na frente, mostra confiança e grava no histórico. |
| **Cadastrar** | Nome + 5 fotos guiadas por pose. Avisa se as fotos não combinam ou se o rosto parece com alguém já cadastrado. |
| **Pessoas** | Lista dos cadastros; editar nome/observação ou apagar. |
| **Histórico** | Leituras por dia (reconhecidos e desconhecidos); filtro e limpeza. |

## Modelo de reconhecimento

O detector (`blaze_face_short_range.tflite`) vem no APK. A rede de embedding não é versionada (é
grande). Duas formas de instalar:

1. **Embutido:** coloque um `.onnx` em `app/src/main/assets/` antes de compilar. Na primeira
   abertura o app copia e ativa.
2. **Importado:** no Início, toque em *Importar modelo .onnx* e escolha o arquivo no aparelho.

O preset é escolhido pelo tamanho de entrada do arquivo:

| Entrada | Preset | Recorte | Limiar L2 |
|---|---|---|---|
| 160 px | FaceNet Inception-ResNet-v1 | caixa + rotação pelos olhos | 0.85 |
| 112 px | AdaFace / ArcFace (IR-50) | gabarito ArcFace por 4 pontos, BGR | 1.05 |

Cada vetor é salvo com o "espaço" do modelo: trocar de modelo não mistura cadastros (refaça os
cadastros depois de trocar).

## Dados (SQLite)

`rostro.db` no armazenamento interno do app:

- `person` — nome, observação, foto (miniatura JPEG)
- `face` — vetores de cada pessoa (`BLOB` float32), por espaço de modelo
- `recognition` — histórico de leituras (mantém as 5000 mais recentes)
- `setting` — chave/valor (modelo ativo)

Backup em nuvem e transferência entre aparelhos estão desligados.

## Build

Android Studio (AGP 9.3, Kotlin 2.2, JDK 21 do Studio). `minSdk 29`.

```
.\gradlew.bat :app:assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
.\gradlew.bat testDebugUnitTest
```

Debug inclui `x86_64` (emulador); release só `arm64-v8a`. O release sai sem assinatura: configure
`signingConfigs` com a sua chave antes de distribuir.

## Estrutura

Ver [AGENTS.md](AGENTS.md).
