# Contribuindo

Obrigado por contribuir com o **Monsters Rush**! Este projeto protege a branch `main`: **nunca faça commit ou push direto na `main`/`master`** — toda mudança entra por *Pull Request*.

## Fluxo de trabalho

1. **Sincronize** a `main` com o remoto:

   ```bash
   git checkout main
   git pull
   ```

2. **Crie uma branch** de feature a partir da `main`:

   ```bash
   git checkout -b feat/minha-mudanca
   ```

3. **Faça as mudanças** e commite na sua branch (o hook de pré-commit roda o build e recusa commits direto na `main`):

   ```bash
   git add .
   git commit -m "feat: descreva a mudança"
   ```

4. **Envie** a branch e **abra um Pull Request**:

   ```bash
   git push -u origin feat/minha-mudanca
   gh pr create --base main --fill
   ```

5. Aguarde a CI (`./gradlew build`) e a revisão. A `main` só recebe mudanças via merge do PR.

## Hooks locais

Os hooks ficam em `.githooks/`. Ative-os uma única vez:

```bash
git config core.hooksPath .githooks
```

| Hook | O que faz |
|------|-----------|
| `pre-commit` | Recusa commits direto na `main`/`master` e roda `./gradlew build` (compile + testes). |
| `pre-push`   | Recusa `git push` direto para a `main`/`master`. |

Para contornar os hooks em casos excepcionais (não recomendado): `git commit --no-verify` / `git push --no-verify`.

## Padrão de commits

Use mensagens no estilo [Conventional Commits](https://www.conventionalcommits.org/), por exemplo `feat:`, `fix:`, `docs:`, `refactor:`, `test:`.
