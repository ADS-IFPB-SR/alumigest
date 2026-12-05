interface CompanySettingsSnapshot {
  companyName: string;
  tradeName: string;
  cnpj: string;
  stateRegistration?: string | null;
  phone: string;
  email?: string | null;
  zipCode?: string | null;
  address: string;
  cityState: string;
}

describe('US-50.4 (DoD Release 1.0): Higienização de Navegação, Configurações da Empresa e Troca de Senha', () => {
  const getApiUrl = () => String(Cypress.env('apiUrl') || 'http://localhost:8081/api/v1');
  const getOperatorEmail = () => String(Cypress.env('e2eEmail') || '');
  const getInitialPasscode = () => String(Cypress.env('e2ePassword') || '');
  const getRotatedPasscode = () => `${getInitialPasscode()}#R1`;

  let initialCompanySettings: CompanySettingsSnapshot | null = null;

  before(() => {
    Cypress.env('skipAutoAuth', true);
    const apiUrl = getApiUrl();
    const operatorEmail = getOperatorEmail();

    expect(
      operatorEmail,
      'Variável Cypress e2eEmail deve estar definida para autenticação E2E'
    ).to.not.equal('');

    cy.request({
      method: 'POST',
      url: `${apiUrl}/auth/login`,
      headers: { 'x-skip-auto-auth': 'true' },
      body: {
        email: operatorEmail,
        password: getInitialPasscode(),
      },
      failOnStatusCode: false,
    }).then((loginRes) => {
      expect(
        loginRes.status,
        `Pré-condição E2E falhou em POST /auth/login para "${operatorEmail}" (verifique se o backend está ativo e se database/seeds/e2e_ci_seeds.sql foi aplicado)`
      ).to.eq(200);
      expect(loginRes.body?.token, 'Token JWT inicial ausente no login de setup')
        .to.be.a('string')
        .and.not.equal('');

      cy.request({
        method: 'GET',
        url: `${apiUrl}/settings/company`,
        headers: {
          Authorization: `Bearer ${String(loginRes.body.token)}`,
          'x-skip-auto-auth': 'true',
        },
        failOnStatusCode: false,
      }).then((settingsRes) => {
        expect(
          settingsRes.status,
          'Pré-condição E2E falhou ao capturar snapshot inicial em GET /settings/company'
        ).to.eq(200);

        const data = settingsRes.body as CompanySettingsSnapshot;
        initialCompanySettings = {
          companyName: data.companyName,
          tradeName: data.tradeName,
          cnpj: data.cnpj,
          stateRegistration: data.stateRegistration ?? '',
          phone: data.phone,
          email: data.email ?? '',
          zipCode: data.zipCode ?? '',
          address: data.address,
          cityState: data.cityState,
        };
      });
    });
  });

  beforeEach(() => {
    Cypress.env('skipAutoAuth', true);
    cy.viewport(1366, 820);
    cy.clearAllLocalStorage();
    cy.clearAllSessionStorage();
  });

  after(() => {
    const apiUrl = getApiUrl();
    const operatorEmail = getOperatorEmail();
    const originalCode = getInitialPasscode();
    const rotatedCode = getRotatedPasscode();

    cy.request({
      method: 'POST',
      url: `${apiUrl}/auth/login`,
      headers: { 'x-skip-auto-auth': 'true' },
      body: {
        email: operatorEmail,
        password: rotatedCode,
      },
      failOnStatusCode: false,
    }).then((rotatedLoginRes) => {
      if (rotatedLoginRes.status === 200 && rotatedLoginRes.body?.token) {
        cy.request({
          method: 'PUT',
          url: `${apiUrl}/auth/password`,
          headers: {
            Authorization: `Bearer ${String(rotatedLoginRes.body.token)}`,
            'x-skip-auto-auth': 'true',
          },
          body: {
            currentPassword: rotatedCode,
            newPassword: originalCode,
            confirmNewPassword: originalCode,
          },
          failOnStatusCode: false,
        });
      }
    });

    if (initialCompanySettings) {
      cy.request({
        method: 'POST',
        url: `${apiUrl}/auth/login`,
        headers: { 'x-skip-auto-auth': 'true' },
        body: {
          email: operatorEmail,
          password: originalCode,
        },
        failOnStatusCode: false,
      }).then((restoreLoginRes) => {
        if (restoreLoginRes.status === 200 && restoreLoginRes.body?.token) {
          cy.request({
            method: 'PUT',
            url: `${apiUrl}/settings/company`,
            headers: {
              Authorization: `Bearer ${String(restoreLoginRes.body.token)}`,
              'x-skip-auto-auth': 'true',
            },
            body: initialCompanySettings,
            failOnStatusCode: false,
          });
        }
      });
    }

    cy.then(() => {
      Cypress.session.clearAllSavedSessions();
      Cypress.env('skipAutoAuth', false);
    });
  });

  it('Cenário 1: Higienização Visual da Release 1.0 (Sidebar, Topbar e Redirecionamento de Rotas Órfãs)', () => {
    const apiUrl = getApiUrl();
    const operatorEmail = getOperatorEmail();

    cy.request({
      method: 'GET',
      url: `${apiUrl}/settings/company`,
      headers: { 'x-skip-auto-auth': 'true' },
      failOnStatusCode: false,
    })
      .its('status')
      .should('eq', 401);

    cy.visit('/configuracoes');
    cy.location('pathname').should('eq', '/login');

    cy.get('[data-testid="login-email-input"]').type(operatorEmail);
    cy.get('[data-testid="login-password-input"]').type(getInitialPasscode());
    cy.get('[data-testid="login-submit-button"]').click();

    cy.location('pathname').should('eq', '/configuracoes');

    // Menus não concluídos e botões estáticos sem função devem estar ausentes
    cy.get('aside nav').within(() => {
      cy.contains('a', /^Dashboard$/i).should('not.exist');
      cy.contains('a', /^Financeiro$/i).should('not.exist');
      cy.contains('a', /^Estoque$/i).should('not.exist');

      cy.get('a').should('have.length', 8);
      cy.get('a[href="/orcamentos"]').should('be.visible');
      cy.get('a[href="/ordens-servico"]').should('be.visible');
      cy.get('a[href="/producao"]').should('be.visible');
      cy.get('a[href="/catalogo"]').should('be.visible');
      cy.get('a[href="/vendas/avulsa"]').should('be.visible');
      cy.get('a[href="/produtos"]').should('be.visible');
      cy.get('a[href="/clientes"]').should('be.visible');
      cy.get('a[href="/configuracoes"]').should('be.visible');
    });

    cy.get('aside').contains('button', /Suporte/i).should('not.exist');
    cy.get('[data-testid="btn-logout"]').should('be.visible');

    cy.get('header').within(() => {
      cy.get('button[aria-label="Notificações"]').should('not.exist');
      cy.contains('notifications').should('not.exist');
      cy.contains('expand_more').should('not.exist');
      cy.get('[data-testid="topbar-user-email"]').should('have.text', operatorEmail);
    });

    // Rotas órfãs redirecionam de forma limpa sem exibir "Em Desenvolvimento"
    for (const orphanRoute of ['/dashboard', '/financeiro', '/rota-inexistente-release1']) {
      cy.visit(orphanRoute);
      cy.location('pathname').should('eq', '/orcamentos');
      cy.contains('Em Desenvolvimento').should('not.exist');
    }
  });

  it('Cenário 2: Fluxo Ponta a Ponta Release 1.0 (Bloqueio -> Login -> Empresa & PDF -> Troca de Senha -> Logout -> Novo Login)', () => {
    const apiUrl = getApiUrl();
    const operatorEmail = getOperatorEmail();
    const currentCode = getInitialPasscode();
    const rotatedCode = getRotatedPasscode();

    // 1. Bloqueio de rota privada
    cy.visit('/configuracoes');
    cy.location('pathname').should('eq', '/login');

    // 2. Login inicial com retorno à rota originalmente tentada (/configuracoes)
    cy.get('[data-testid="login-email-input"]').type(operatorEmail);
    cy.get('[data-testid="login-password-input"]').type(currentCode);
    cy.get('[data-testid="login-submit-button"]').click();

    cy.location('pathname').should('eq', '/configuracoes');
    cy.get('[data-cy="settings-tab-company"]').should('have.attr', 'aria-selected', 'true');

    // 3. Edição dos dados institucionais da empresa, máscaras, preview e persistência
    cy.get('[data-cy="settings-company-name"]').should('be.visible').and('not.have.value', '');

    cy.get('img[alt="Logomarca oficial da empresa"]')
      .should('be.visible')
      .and(($img) => {
        const imgEl = $img[0] as HTMLImageElement;
        expect(imgEl.complete).to.eq(true);
        expect(imgEl.naturalWidth).to.be.greaterThan(0);
      });
    cy.get('[data-testid="company-header-preview"]').should('not.contain.text', 'ALUMI');

    cy.intercept('PUT', '**/api/v1/settings/company').as('updateCompanySettings');

    // 3a. CA-02 (Issue #612): Entradas inválidas exibem erro inline sem disparar PUT
    cy.get('[data-cy="settings-company-name"]').clear();
    cy.get('[data-cy="settings-cnpj"]')
      .clear()
      .type('11111111111111')
      .should('have.value', '11.111.111/1111-11');
    cy.get('[data-cy="settings-email"]').clear().type('email-invalido@dominio..com');
    cy.get('[data-cy="settings-save-button"]').click();

    cy.contains('A razão social é obrigatória').should('be.visible');
    cy.contains('CNPJ inválido').should('be.visible');
    cy.contains('E-mail inválido').should('be.visible');
    cy.get('[data-cy="settings-cnpj"]').should('have.attr', 'aria-invalid', 'true');
    cy.get('[data-cy="settings-email"]').should('have.attr', 'aria-invalid', 'true');
    cy.get('@updateCompanySettings.all').should('have.length', 0);

    // 3b. CA-02 (Issue #612): Backend rejeita payload inválido com HTTP 400 e validationErrors
    cy.window().then((win) => {
      const jwtToken = win.localStorage.getItem('alumigest_auth_token');
      expect(jwtToken).to.be.a('string').and.not.equal('');

      cy.request({
        method: 'PUT',
        url: `${apiUrl}/settings/company`,
        headers: {
          Authorization: `Bearer ${jwtToken}`,
          'x-skip-auto-auth': 'true',
        },
        body: {
          companyName: '',
          tradeName: 'AlumiGest Release 1.0',
          cnpj: '11.111.111/1111-11',
          stateRegistration: '',
          phone: '(83) 98877-6655',
          email: 'email-malformado',
          zipCode: '58800-123',
          address: 'Av. Release 1.0, 500 - Distrito Industrial',
          cityState: 'Sousa - PB',
        },
        failOnStatusCode: false,
      }).then((invalidPutRes) => {
        expect(invalidPutRes.status).to.eq(400);
        const validationErrors = invalidPutRes.body?.validationErrors as
          | Array<{ field?: string; message?: string }>
          | undefined;
        expect(validationErrors).to.be.an('array').and.have.length.greaterThan(0);
        const invalidFields = (validationErrors ?? []).map((err) => err.field);
        expect(invalidFields).to.include.members(['companyName', 'cnpj', 'email']);
      });
    });

    // 3c. Preenchimento válido, máscaras, preview A4 em tempo real e persistência
    cy.get('[data-cy="settings-company-name"]').clear().type('AlumiGest Homologação LTDA');
    cy.get('[data-cy="settings-trade-name"]').clear().type('AlumiGest Release 1.0');
    cy.get('[data-cy="settings-cnpj"]').clear().type('11222333000181').should('have.value', '11.222.333/0001-81');
    cy.get('[data-cy="settings-phone"]').clear().type('83988776655').should('have.value', '(83) 98877-6655');
    cy.get('[data-cy="settings-email"]').clear().type('contato@alumigest.com.br');
    cy.get('[data-cy="settings-zip-code"]').clear().type('58800123').should('have.value', '58800-123');
    cy.get('[data-cy="settings-address"]').clear().type('Av. Release 1.0, 500 - Distrito Industrial');
    cy.get('[data-cy="settings-city-state"]').clear().type('Sousa - PB');

    cy.get('[data-testid="preview-trade-name"]').should('have.text', 'AlumiGest Release 1.0');
    cy.get('[data-testid="preview-company-name"]').should('have.text', 'AlumiGest Homologação LTDA');
    cy.get('[data-testid="preview-phone"]').should('have.text', '(83) 98877-6655');
    cy.get('[data-testid="preview-email"]').should('have.text', 'contato@alumigest.com.br');
    cy.get('[data-testid="preview-address"]').should(
      'contain.text',
      'Av. Release 1.0, 500 - Distrito Industrial • Sousa - PB • CEP 58800-123'
    );

    cy.get('[data-cy="settings-save-button"]').click();
    cy.wait('@updateCompanySettings').its('response.statusCode').should('eq', 200);
    cy.contains('Dados da empresa atualizados com sucesso!').should('be.visible');

    // Recarrega a página para confirmar persistência no backend
    cy.reload();
    cy.get('[data-cy="settings-company-name"]').should('have.value', 'AlumiGest Homologação LTDA');
    cy.get('[data-cy="settings-trade-name"]').should('have.value', 'AlumiGest Release 1.0');
    cy.get('[data-testid="preview-trade-name"]').should('have.text', 'AlumiGest Release 1.0');

    // Valida geração dinâmica de PDF A4 e Etiquetas Térmicas (US-50.3) após atualização
    cy.window().then((win) => {
      const jwtToken = win.localStorage.getItem('alumigest_auth_token');
      expect(jwtToken).to.be.a('string').and.not.equal('');

      cy.request({
        method: 'GET',
        url: `${apiUrl}/part-sales?size=1&status=APPROVED`,
        headers: {
          Authorization: `Bearer ${jwtToken}`,
          'x-skip-auto-auth': 'true',
        },
      }).then((salesRes) => {
        expect(salesRes.status).to.eq(200);
        const firstSale = salesRes.body?.content?.[0] as { id?: string } | undefined;
        expect(
          firstSale?.id,
          'Deve existir ao menos uma venda avulsa aprovada para validar PDF e etiquetas (aplique database/seeds/e2e_ci_seeds.sql)'
        )
          .to.be.a('string')
          .and.not.equal('');
        const saleId = String(firstSale?.id);

        cy.request({
          method: 'GET',
          url: `${apiUrl}/part-sales/${saleId}/pdf`,
          headers: {
            Authorization: `Bearer ${jwtToken}`,
            'x-skip-auto-auth': 'true',
          },
          encoding: 'binary',
        }).then((pdfRes) => {
          expect(pdfRes.status).to.eq(200);
          expect(pdfRes.headers['content-type']).to.include('application/pdf');
          expect(String(pdfRes.body)).to.include('%PDF-');
        });

        cy.request({
          method: 'GET',
          url: `${apiUrl}/part-sales/${saleId}/labels-pdf`,
          headers: {
            Authorization: `Bearer ${jwtToken}`,
            'x-skip-auto-auth': 'true',
          },
          encoding: 'binary',
        }).then((labelsRes) => {
          expect(labelsRes.status).to.eq(200);
          expect(labelsRes.headers['content-type']).to.include('application/pdf');
          expect(String(labelsRes.body)).to.include('%PDF-');
        });
      });
    });

    // 4. Troca de senha na aba Segurança da Conta (US-49)
    cy.get('[data-cy="settings-tab-security"]').click();
    cy.get('[data-testid="change-password-card"]').should('be.visible');

    cy.get('[data-testid="current-password-input"]').type(currentCode);
    cy.get('[data-testid="new-password-input"]').type(rotatedCode);
    cy.get('[data-testid="confirm-new-password-input"]').type(rotatedCode);

    cy.intercept('PUT', '**/api/v1/auth/password').as('changePassword');
    cy.get('[data-testid="change-password-submit-button"]').click();
    cy.wait('@changePassword').its('response.statusCode').should('eq', 200);
    cy.contains(/Senha alterada com sucesso/i).should('be.visible');

    cy.get('[data-testid="current-password-input"]').should('have.value', '');
    cy.get('[data-testid="new-password-input"]').should('have.value', '');
    cy.get('[data-testid="confirm-new-password-input"]').should('have.value', '');

    // 5. Logout explícito e bloqueio de retorno
    cy.get('[data-testid="btn-logout"]').click();
    cy.location('pathname').should('eq', '/login');
    cy.window().then((win) => {
      expect(win.localStorage.getItem('alumigest_auth_token')).to.equal(null);
      expect(win.localStorage.getItem('alumigest_auth_user')).to.equal(null);
    });

    cy.visit('/configuracoes');
    cy.location('pathname').should('eq', '/login');

    // 6. Tentativa com a senha antiga deve falhar (401)
    cy.get('[data-testid="login-email-input"]').type(operatorEmail);
    cy.get('[data-testid="login-password-input"]').type(currentCode);
    cy.get('[data-testid="login-submit-button"]').click();

    cy.get('[data-testid="login-error-alert"]')
      .should('be.visible')
      .and('contain.text', 'E-mail ou senha inválidos');
    cy.location('pathname').should('eq', '/login');

    // 7. Novo login com a senha alterada deve retornar para /configuracoes (preservado por ProtectedRoute)
    cy.get('[data-testid="login-password-input"]').clear().type(rotatedCode);
    cy.get('[data-testid="login-submit-button"]').click();

    cy.location('pathname').should('eq', '/configuracoes');
    cy.get('[data-testid="topbar-user-email"]').should('have.text', operatorEmail);

    // 8. Restaura a senha padrão E2E via UI para manter o ambiente idempotente
    cy.get('[data-cy="settings-tab-security"]').click();
    cy.get('[data-testid="current-password-input"]').type(rotatedCode);
    cy.get('[data-testid="new-password-input"]').type(currentCode);
    cy.get('[data-testid="confirm-new-password-input"]').type(currentCode);
    cy.get('[data-testid="change-password-submit-button"]').click();
    cy.wait('@changePassword').its('response.statusCode').should('eq', 200);
  });
});
