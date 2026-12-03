describe('US-48.3: Autenticação JWT, ProtectedRoute, Sessão Axios e Logout Real', () => {
  const getValidEmail = () => String(Cypress.env('e2eEmail') || '');
  const getValidPassword = () => String(Cypress.env('e2ePassword') || '');

  before(() => {
    Cypress.env('skipAutoAuth', true);
  });

  after(() => {
    Cypress.env('skipAutoAuth', false);
  });

  beforeEach(() => {
    Cypress.env('skipAutoAuth', true);
    cy.viewport(1280, 800);
    cy.clearAllLocalStorage();
    cy.clearAllSessionStorage();
  });

  it('Cenário 1: Deve bloquear acesso anônimo às rotas internas redirecionando para /login', () => {
    const privateRoutes = [
      '/',
      '/orcamentos',
      '/ordens-servico',
      '/producao',
      '/clientes',
      '/configuracoes',
    ];

    for (const route of privateRoutes) {
      cy.visit(route);
      cy.location('pathname').should('eq', '/login');
      cy.get('[data-testid="login-submit-button"]').should('be.visible');
    }
  });

  it('Cenário 2: Deve validar campos via Zod, alternar visibilidade/tema e não expor auto-cadastro (RN-01)', () => {
    cy.visit('/login');

    cy.contains(/criar conta/i).should('not.exist');
    cy.contains(/cadastre-se/i).should('not.exist');
    cy.contains(/esqueci minha senha/i).should('not.exist');

    cy.get('[data-testid="login-submit-button"]').click();
    cy.contains('O e-mail é obrigatório').should('be.visible');
    cy.contains('A senha é obrigatória').should('be.visible');

    cy.get('[data-testid="login-email-input"]').type('email-invalido');
    cy.get('[data-testid="login-submit-button"]').click();
    cy.contains('Informe um e-mail válido').should('be.visible');

    cy.get('[data-testid="login-password-input"]').should('have.attr', 'type', 'password');
    cy.get('[data-testid="toggle-password-visibility"]').click();
    cy.get('[data-testid="login-password-input"]').should('have.attr', 'type', 'text');

    cy.get('[data-testid="login-theme-toggle"]').click();
    cy.get('html').should('have.class', 'dark');
    cy.get('[data-testid="login-theme-toggle"]').click();
    cy.get('html').should('not.have.class', 'dark');
  });

  it('Cenário 3: Deve exibir HTTP 401 uniforme para senha errada e e-mail inexistente sem salvar sessão', () => {
    cy.visit('/login');

    cy.get('[data-testid="login-email-input"]').type(getValidEmail());
    cy.get('[data-testid="login-password-input"]').type('SenhaErrada#999');
    cy.get('[data-testid="login-submit-button"]').click();

    cy.get('[data-testid="login-error-alert"]')
      .should('be.visible')
      .and('contain.text', 'E-mail ou senha inválidos');
    cy.location('pathname').should('eq', '/login');

    cy.get('[data-testid="login-email-input"]').clear().type('inexistente@alumigest.com');
    cy.get('[data-testid="login-password-input"]').clear().type('QualquerSenha123');
    cy.get('[data-testid="login-submit-button"]').click();

    cy.get('[data-testid="login-error-alert"]')
      .should('be.visible')
      .and('contain.text', 'E-mail ou senha inválidos');

    cy.window().then((win) => {
      expect(win.localStorage.getItem('alumigest_auth_token')).to.equal(null);
      expect(win.localStorage.getItem('alumigest_auth_user')).to.equal(null);
    });
  });

  it('Cenário 4: Deve autenticar, redirecionar para rota originalmente tentada e exibir operador real na Topbar', () => {
    const email = getValidEmail();

    cy.visit('/clientes');
    cy.location('pathname').should('eq', '/login');

    cy.get('[data-testid="login-email-input"]').type(email);
    cy.get('[data-testid="login-password-input"]').type(getValidPassword());
    cy.get('[data-testid="login-submit-button"]').click();

    cy.location('pathname').should('eq', '/clientes');
    cy.get('[data-testid="topbar-user-name"]')
      .should('be.visible')
      .and('not.have.text', 'Admin');
    cy.get('[data-testid="topbar-user-email"]').should('have.text', email);

    cy.window().then((win) => {
      expect(win.localStorage.getItem('alumigest_auth_token')).to.be.a('string').and.not.equal('');
      expect(win.localStorage.getItem('alumigest_auth_user')).to.contain(email);
    });

    // Usuário autenticado ao visitar /login deve ser redirecionado para /orcamentos
    cy.visit('/login');
    cy.location('pathname').should('eq', '/orcamentos');
  });

  it('Cenário 5: Deve rejeitar token adulterado no localStorage (fail-closed) e limpar sessão', () => {
    cy.intercept('GET', '**/api/v1/auth/me').as('verifySession');

    cy.visit('/configuracoes', {
      onBeforeLoad(win) {
        win.localStorage.setItem('alumigest_auth_token', 'forged.invalid.token');
        win.localStorage.setItem(
          'alumigest_auth_user',
          JSON.stringify({ id: 'fake', name: 'Invasor', email: 'fake@alumigest.com' })
        );
      },
    });

    cy.wait('@verifySession').its('response.statusCode').should('eq', 401);
    cy.location('pathname').should('eq', '/login');
    cy.window().then((win) => {
      expect(win.localStorage.getItem('alumigest_auth_token')).to.equal(null);
      expect(win.localStorage.getItem('alumigest_auth_user')).to.equal(null);
    });
  });

  it('Cenário 6: Deve encerrar sessão real pelo botão Sair e bloquear retorno à rota protegida', () => {
    const email = getValidEmail();

    cy.visit('/login');
    cy.get('[data-testid="login-email-input"]').type(email);
    cy.get('[data-testid="login-password-input"]').type(getValidPassword());
    cy.get('[data-testid="login-submit-button"]').click();

    cy.location('pathname').should('eq', '/orcamentos');

    // Cria entrada real no histórico antes do logout (que navega com replace: true)
    cy.get('aside nav a[href="/clientes"]').click();
    cy.location('pathname').should('eq', '/clientes');

    cy.get('[data-testid="btn-logout"]').click();

    cy.location('pathname').should('eq', '/login');
    cy.window().then((win) => {
      expect(win.localStorage.getItem('alumigest_auth_token')).to.equal(null);
      expect(win.localStorage.getItem('alumigest_auth_user')).to.equal(null);
    });

    cy.go('back');
    cy.location('pathname').should('eq', '/login');

    cy.visit('/orcamentos');
    cy.location('pathname').should('eq', '/login');
  });

  it('Cenário 7: Deve suportar cy.login() com cy.session() para fluxos autenticados', () => {
    Cypress.env('skipAutoAuth', false);
    cy.login(getValidEmail(), getValidPassword());
    cy.visit('/orcamentos');
    cy.location('pathname').should('eq', '/orcamentos');
    cy.get('[data-testid="topbar-user-email"]').should('have.text', getValidEmail());
  });

  it('Cenário 8: Deve encerrar sessão e redirecionar para /login ao receber HTTP 401 em rota privada', () => {
    const email = getValidEmail();

    cy.visit('/login');
    cy.get('[data-testid="login-email-input"]').type(email);
    cy.get('[data-testid="login-password-input"]').type(getValidPassword());
    cy.get('[data-testid="login-submit-button"]').click();

    cy.location('pathname').should('eq', '/orcamentos');

    cy.intercept('GET', '**/api/v1/part-sales*', {
      statusCode: 401,
      body: { message: 'Token JWT expirado' },
    }).as('unauthorizedPartSales');

    cy.get('aside nav a[href="/vendas/avulsa"]').click();
    cy.wait('@unauthorizedPartSales').its('response.statusCode').should('eq', 401);

    cy.location('pathname').should('eq', '/login');
    cy.window().then((win) => {
      expect(win.localStorage.getItem('alumigest_auth_token')).to.equal(null);
      expect(win.localStorage.getItem('alumigest_auth_user')).to.equal(null);
    });
  });
});
