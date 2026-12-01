# Infraestrutura AWS do PacoPix

Esta configuração Terraform cria:

- Uma instância Ubuntu no Lightsail, no plano Linux de 2 GB.
- Um IP público fixo.
- SSH (porta 22) e aplicação (porta 8080) acessíveis publicamente; SSH exige a chave privada correspondente à chave registrada no Lightsail.
- Um repositório privado no ECR, com verificação de imagens e retenção das cinco imagens mais recentes.
- Acesso OIDC do GitHub Actions, limitado ao repositório e à branch `main`, com permissões de ECR.

A confiança OIDC usa o `sub` imutável do GitHub, com IDs do proprietário (`227491348`) e do repositório (`1338768914`). Se você copiar esta configuração para outro repositório, atualize `github_repository`, `github_owner_id` e `github_repository_id`.

O workflow de CI existente permanece intacto. O workflow separado `Deploy` espera o CI concluir com sucesso na `main`, publica a imagem testada e atualiza a instância Lightsail por SSH.

## 1. Confira o crédito e configure um alerta

No Billing da AWS, confirme a validade do crédito e os serviços elegíveis. Configure um alerta no AWS Budgets antes de criar os recursos. O plano Lightsail de 2 GB está listado atualmente a US$ 12/mês; ECR, tráfego ou outros usos da conta podem acrescentar custos. O alerta avisa sobre gastos, mas não desliga os recursos.

## 2. Instale e configure as ferramentas

Instale Terraform e AWS CLI. Confira se os dois comandos funcionam:

```bash
terraform -version
aws --version
```

Configure um perfil da AWS com permissões para criar recursos Lightsail, ECR, provedores OIDC do IAM, roles e policies. Não use as credenciais da conta root.

Se já existir na conta um provedor OIDC do GitHub Actions (`token.actions.githubusercontent.com`), importe-o para o state do Terraform antes do `apply` em vez de tentar criar outro igual.

```bash
aws configure --profile pacopix
aws sts get-caller-identity --profile pacopix
```

## 3. Crie a chave SSH

```bash
ssh-keygen -t ed25519 -f ~/.ssh/pacopix_lightsail -C pacopix-deploy
```

Mantenha `~/.ssh/pacopix_lightsail` privado. O Terraform lê somente o arquivo `.pub`. A porta SSH fica acessível pela internet para permitir conexão dos runners com IP dinâmico do GitHub; o login continua exigindo a chave privada.

## 4. Configure as variáveis do Terraform

Na raiz do projeto:

```bash
cd infra/terraform
cp terraform.tfvars.example terraform.tfvars
```

Edite `terraform.tfvars` e mantenha `aws_region` e `availability_zone` compatíveis; por exemplo, `us-east-1` com `us-east-1a`. Remova a linha `admin_cidr` caso ela exista no arquivo de uma configuração anterior. O arquivo `terraform.tfvars` é ignorado pelo Git.

## 5. Revise e crie a infraestrutura

```bash
export AWS_PROFILE=pacopix
terraform init
terraform fmt -check
terraform validate
terraform plan -out=pacopix.tfplan
terraform show pacopix.tfplan
```

Leia o plano e confirme conta, região, plano Lightsail e recursos. Só então aplique:

```bash
terraform apply pacopix.tfplan
```

O `apply` cria recursos AWS e pode gerar cobrança. O Terraform grava o state nesta pasta; mantenha esse arquivo protegido e não o envie ao Git. Consulte os valores criados com:

```bash
terraform output
terraform output -raw public_ip
terraform output -raw ecr_repository_url
terraform output -raw github_actions_role_arn
```

## 6. Cadastre as variáveis do repositório GitHub

No repositório, abra **Settings → Secrets and variables → Actions → Variables** e cadastre:

| Variável | Valor |
| --- | --- |
| `AWS_REGION` | A mesma região do Terraform, por exemplo `us-east-1` |
| `AWS_ROLE_ARN` | Saída de `terraform output -raw github_actions_role_arn` |
| `ECR_REPOSITORY_URL` | Saída de `terraform output -raw ecr_repository_url` |
| `LIGHTSAIL_HOST` | Saída de `terraform output -raw public_ip` |

## 7. Cadastre os secrets do GitHub

Em **Settings → Secrets and variables → Actions → Secrets**, cadastre:

| Secret | Valor |
| --- | --- |
| `LIGHTSAIL_SSH_PRIVATE_KEY` | Conteúdo de `~/.ssh/pacopix_lightsail` (chave privada, sem `.pub`) |
| `LIGHTSAIL_KNOWN_HOSTS` | Linha verificada da chave SSH do servidor Lightsail |
| `POSTGRES_DB` | `pacopix-db` |
| `POSTGRES_USER` | `pacopix` |
| `POSTGRES_PASSWORD` | Senha forte; por exemplo, gere com `openssl rand -hex 32` |

Depois de criar a instância, obtenha uma linha de host key com `ssh-keyscan -H "$(terraform output -raw public_ip)"`. Confira a impressão digital do servidor antes de confiar nela. As credenciais do banco ficam nos GitHub Secrets, não no repositório.

## 8. Faça o deploy

O workflow `Deploy` é acionado quando o workflow existente `CI` termina com sucesso na `main`. Envie ou faça merge das mudanças nessa branch; depois que o CI passar, o `Deploy` constrói a imagem, envia ao ECR, copia o Compose e as variáveis de runtime para o Lightsail e reinicia a aplicação.

Quando o workflow terminar, acesse `http://<LIGHTSAIL_HOST>:8080`. Esse endpoint de demonstração usa HTTP. Antes de disponibilizar o sistema publicamente, configure domínio e HTTPS.

## 9. Remova os recursos quando terminar

Nesta pasta, revise o plano de destruição antes de apagar os recursos AWS:

```bash
terraform plan -destroy
terraform destroy
```

Destruir a instância Lightsail também apaga os dados PostgreSQL que estiverem no disco dela. Faça backup antes se precisar conservar os dados.
