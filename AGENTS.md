# Rostro — arquitetura

## Regras

- **Nada sai do aparelho.** Sem `INTERNET` no manifesto, sem cliente HTTP, sem SDK de terceiros
  que fale com servidor. Persistência só no SQLite (`core:data`).
- **Feature não depende de feature.** Navegação entre telas fica no `app`.
- **Só o `AppContainer` instancia implementações.** ViewModels recebem contratos (`I*`) ou as
  classes de `core:*` já montadas.
- ViewModel fino: chama store/pipeline fora da main thread e publica um `StateFlow` de estado.
  Regra de comparação/cadastro mora em `core:recognition` (pura, testada).

## Módulos

```
app ──► feature:* ──► core:*
core:recognition ──► core:ml, core:data
core:ml ──► core:data
core:camera, core:designsystem, core:data   sem dependência interna
```

| Módulo | Conteúdo |
|---|---|
| `app` | `RostroApplication`, `MainActivity`, `di/AppContainer`, `navigation/RostroNavHost` |
| `core:data` | `db/RostroDatabase` (SQLiteOpenHelper), `contract/` (`IPersonStore`, `IRecognitionLog`, `ISettingsStore`), `store/Sqlite*`, `model/` |
| `core:ml` | `face/` (detector, recorte FaceNet/ArcFace, embedder ONNX, pose), `store/ModelStore`, `pipeline/FacePipeline` |
| `core:recognition` | `matcher/` (`FaceMatcher`, `IdentityVoter`, `ConfidencePolicy`), `enroll/EnrollmentPolicy` |
| `core:camera` | `CameraController` (câmera com ciclo de vida próprio), `CameraHub` (entrega de quadros), `CameraViewport`, `PreviewMapping` |
| `core:designsystem` | `theme/` (`RostroColors`, `RostroType`, `RostroTheme`) e `component/` |
| `feature:hub` | início, status/importação do modelo |
| `feature:recognize` | reconhecimento ao vivo |
| `feature:enroll` | cadastro guiado |
| `feature:people` | lista/edição de cadastros |
| `feature:history` | histórico de leituras |

Cada feature: `view/` (tela + `*Actions`), `viewmodel/`, `state/` quando o estado é grande.

## Design

Claro e editorial: papel quente (`Paper`), tinta (`Ink`) e um único destaque vermelhão
(`Vermilion`). Títulos serifados, corpo sem serifa, rótulos pequenos em caixa alta. Telas de câmera
usam o palco escuro (`Stage`) com painel em papel ao lado. Cantos grandes (28–36 dp), botões em
pílula. Ícones são desenhados em `Canvas` (`Glyphs.kt`), sem biblioteca de ícones.
