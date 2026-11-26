# 💄 BeautyStock

Aplicação Android para **gestão de stock de produtos de beleza**: registo de produtos, controlo das existências com alertas de stock baixo, organização por categorias e acesso protegido por conta de utilizador. Os dados ficam numa base de dados local (Room), por isso a app funciona sem ligação à internet.

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat&logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=flat&logo=android&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite-003B57?style=flat&logo=sqlite&logoColor=white)
![Material Design](https://img.shields.io/badge/Material_Design-757575?style=flat&logo=materialdesign&logoColor=white)

---

## 📸 Ecrãs

<table>
<tr>
<td align="center"><img src="screenshots/onboarding1.jpg" width="200" alt="Boas-vindas"><br><sub>Boas-vindas</sub></td>
<td align="center"><img src="screenshots/login.jpg" width="200" alt="Login"><br><sub>Login</sub></td>
<td align="center"><img src="screenshots/painel.jpg" width="200" alt="Painel inicial"><br><sub>Painel inicial</sub></td>
<td align="center"><img src="screenshots/produtos.jpg" width="200" alt="Lista de produtos"><br><sub>Produtos e filtros</sub></td>
</tr>
<tr>
<td align="center"><img src="screenshots/detalhe.jpg" width="200" alt="Detalhe do produto"><br><sub>Detalhe do produto</sub></td>
<td align="center"><img src="screenshots/novo-produto.jpg" width="200" alt="Novo produto"><br><sub>Novo produto</sub></td>
<td align="center"><img src="screenshots/categorias.jpg" width="200" alt="Categorias"><br><sub>Categorias</sub></td>
<td align="center"><img src="screenshots/onboarding2.jpg" width="200" alt="Onboarding"><br><sub>Onboarding</sub></td>
</tr>
</table>

---

## ✨ Funcionalidades

**Conta e acesso**
- Ecrã de arranque (splash) e onboarding com várias páginas
- Registo, início de sessão e recuperação da palavra-passe através de pergunta de segurança
- Palavras-passe e respostas guardadas como resumo **SHA-256 com sal aleatório** por conta, nunca em texto simples

**Painel inicial**
- Resumo do stock: total de produtos, categorias ativas, produtos em alerta e esgotados
- Gráfico de barras e atalhos para as ações mais usadas

**Produtos**
- Registo completo: nome, categoria, SKU, código de barras, preço de venda e de custo, IVA, quantidade, stock mínimo, unidade, lote, validade, fornecedor, localização em armazém e imagem (galeria ou imagem da app)
- Validação de todos os campos do formulário
- Cálculo automático do valor em stock, do lucro por unidade e da margem
- Entradas e saídas de stock no ecrã de detalhes
- Pesquisa por texto, filtros por estado do stock e por categoria, e ordenação por quantidade

**Stock e categorias**
- Classificação automática do stock (**em stock / stock baixo / esgotado**), com cores e ícones próprios
- 6 categorias: Maquilhagem, Perfumes, Cuidados de rosto, Cuidados de corpo, Cabelo e Acessórios
- Produtos de demonstração criados no primeiro arranque, para testar logo a app

**Outros**
- App disponível em **português e inglês**, com mudança de idioma dentro da própria app
- Navegação inferior e mensagens de sucesso, aviso e erro

## 🛠️ Tecnologias

| Área | Tecnologia |
|---|---|
| Linguagem | Kotlin |
| Plataforma | Android (minSdk 24 · targetSdk 36) |
| Base de dados | Room (SQLite) com KSP |
| Interface | XML Layouts, View Binding, Material Components, RecyclerView, ViewPager2 |
| Testes | JUnit 4 |
| Build | Gradle (Kotlin DSL) com version catalog |

## 🏗️ Arquitetura

```
app/src/main/java/com/example/beautystock/
├── activities/   # Ecrãs: Splash, Onboarding, Login, Registo, Recuperação, Painel, Produtos, Detalhes, Categorias, Mais
├── adapter/      # Adapters do RecyclerView e do ViewPager2
├── dao/          # Acesso a dados (ProductDao, UserDao)
├── database/     # Configuração da base de dados Room
├── model/        # Entidades (ProductModel, UserModel)
├── ui/           # Componentes reutilizáveis (BaseActivity, BottomNav, MiniBarChart, mensagens)
└── util/         # Regras de negócio: segurança, validação, níveis de stock, IVA, moeda, idioma
```

As regras de negócio (validação, níveis de stock, segurança) estão em classes próprias dentro de `util/`, separadas dos ecrãs. Assim, a lista, os detalhes, os filtros e os alertas usam sempre os mesmos critérios, e essas regras podem ser testadas de forma isolada.

## 🧪 Testes

**24 testes unitários** cobrem as regras principais:

| Classe de teste | O que verifica |
|---|---|
| `ProductValidatorTest` | Validação dos campos do formulário de produto |
| `StockLevelTest` | Classificação do stock (esgotado, baixo, ok) |
| `SecurityTest` | Geração e verificação dos resumos das palavras-passe |
| `CategoriesTest` | Lista de categorias e filtros |

```bash
./gradlew test
```

## ▶️ Como executar

1. Clonar o repositório
   ```bash
   git clone https://github.com/hannasampaio/BeautyStock.git
   ```
2. Abrir a pasta no **Android Studio**
3. Esperar pela sincronização do Gradle
4. Correr num emulador ou num dispositivo com Android 7.0 ou superior

### 🔑 Contas de demonstração

Na primeira vez que a app é aberta, são criadas três contas e alguns produtos de exemplo:

| Utilizador | Palavra-passe |
|---|---|
| `hanna` | `beauty123` |
| `admin` | `password123` |
| `cesae` | `cesae` |

---

Desenvolvido por **Hanna Sampaio** · [LinkedIn](https://www.linkedin.com/in/hannasampaio7/) · [GitHub](https://github.com/hannasampaio)
