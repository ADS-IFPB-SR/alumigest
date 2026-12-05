// cypress/support/e2e.ts

/// <reference types="cypress" />

declare namespace Cypress {
  interface Chainable {
    login(email?: string, password?: string): Chainable<void>;
    logout(): Chainable<void>;
    highlight(durationMs?: number): Chainable<JQuery<HTMLElement>>;
    selectRequiredMaterialsStep2(): Chainable<void>;
    createClientAPI(clientOverrides?: any): Chainable<Response<any>>;
    createProductAPI(body?: any): Chainable<Response<any>>;
    createGlassAPI(glassOverrides?: any): Chainable<Response<any>>;
    createAluminumProfileAPI(profileOverrides?: any): Chainable<Response<any>>;
    createHardwareAPI(hardwareOverrides?: any): Chainable<Response<any>>;
    // Novo comando genérico para limpeza
    deleteEntityAPI(endpoint: string, id: string | number): Chainable<Response<any>>;
  }
}

// ==========================================
// 0. AUTENTICAÇÃO JWT E2E (SPRING SECURITY 6 STATELESS + AUTHCONTEXT)
// ==========================================
const getApiUrl = () => Cypress.env('apiUrl') || 'http://localhost:8081/api/v1';
const getE2eEmail = () => Cypress.env('e2eEmail') || 'e2e@alumigest.com';
const getE2ePassword = () => Cypress.env('e2ePassword') || 'AlumiGestE2E#2026!';
const SKIP_AUTO_AUTH_HEADER = 'x-skip-auto-auth';
const AUTH_TOKEN_STORAGE_KEY = 'alumigest_auth_token';
const AUTH_USER_STORAGE_KEY = 'alumigest_auth_user';
const MOCK_FALLBACK_TOKEN = 'e2e-mock-jwt-token';

// Centraliza credenciais padrão para que specs não dupliquem literais de senha
if (!Cypress.env('e2eEmail')) {
  Cypress.env('e2eEmail', getE2eEmail());
}
if (!Cypress.env('e2ePassword')) {
  Cypress.env('e2ePassword', getE2ePassword());
}

interface E2eAuthUser {
  id: string;
  name: string;
  email: string;
}

let cachedAuthToken: string | null = null;
let cachedAuthUser: E2eAuthUser | null = null;

function isAutoAuthDisabled(): boolean {
  return Cypress.env('skipAutoAuth') === true;
}

function isMockAuthEnabled(): boolean {
  return Cypress.env('mockAuth') === true;
}

function buildFallbackAuthUser(email = getE2eEmail()): E2eAuthUser {
  return {
    id: '00000000-0000-0000-0000-000000000001',
    name: 'Operador E2E',
    email,
  };
}

function applySessionToStorage(win: Window, token: string, user: E2eAuthUser): void {
  win.localStorage.setItem(AUTH_TOKEN_STORAGE_KEY, token);
  win.localStorage.setItem(AUTH_USER_STORAGE_KEY, JSON.stringify(user));
}

function isLoginRouteTarget(url: unknown): boolean {
  return typeof url === 'string' && /\/login(?:\/|\?|$|#)/.test(url);
}

function hasHeaderCaseInsensitive(headers: Record<string, unknown> | undefined, name: string): boolean {
  if (!headers) {
    return false;
  }
  const target = name.toLowerCase();
  return Object.keys(headers).some((key) => key.toLowerCase() === target);
}

function stripSkipAutoAuthHeader(
  headers?: Record<string, unknown>
): { cleanedHeaders?: Record<string, unknown>; skipRequested: boolean } {
  if (!headers) {
    return { cleanedHeaders: headers, skipRequested: false };
  }
  let skipRequested = false;
  const cleanedHeaders: Record<string, unknown> = {};
  for (const [key, value] of Object.entries(headers)) {
    if (key.toLowerCase() === SKIP_AUTO_AUTH_HEADER) {
      skipRequested = true;
    } else {
      cleanedHeaders[key] = value;
    }
  }
  return { cleanedHeaders, skipRequested };
}

function normalizeRequestOptions(args: unknown[]): Partial<Cypress.RequestOptions> {
  const [first, second, third] = args;
  if (typeof first === 'object' && first !== null) {
    return { ...(first as Partial<Cypress.RequestOptions>) };
  }
  if (typeof first === 'string' && typeof second === 'string') {
    return {
      method: first as Cypress.HttpMethod,
      url: second,
      ...(third !== undefined ? { body: third as Cypress.RequestBody } : {}),
    };
  }
  return {
    url: String(first),
    ...(second !== undefined ? { body: second as Cypress.RequestBody } : {}),
  };
}

function shouldAttachAuthHeader(url?: string, headers?: Record<string, unknown>): boolean {
  if (isAutoAuthDisabled() || !url || !url.includes('/api/') || url.includes('/auth/login')) {
    return false;
  }
  return !hasHeaderCaseInsensitive(headers, 'authorization');
}

function cacheLoginResponse(body: { token?: unknown; user?: Partial<E2eAuthUser> } | undefined, email: string): string {
  const token = body?.token;
  if (!token || typeof token !== 'string') {
    throw new Error('Token JWT ausente na resposta de autenticação E2E.');
  }
  cachedAuthToken = token;
  cachedAuthUser =
    body?.user?.id && body?.user?.name && body?.user?.email
      ? { id: body.user.id, name: body.user.name, email: body.user.email }
      : buildFallbackAuthUser(email);
  return token;
}

function parseStoredAuthUser(rawUser: string | null | undefined, fallbackEmail: string): E2eAuthUser {
  if (rawUser) {
    try {
      const parsed = JSON.parse(rawUser) as Partial<E2eAuthUser>;
      if (parsed.id && parsed.name && parsed.email) {
        return {
          id: parsed.id,
          name: parsed.name,
          email: parsed.email,
        };
      }
    } catch {
      // Fallback abaixo caso o JSON armazenado esteja inválido
    }
  }
  return buildFallbackAuthUser(fallbackEmail);
}

function hydrateCachedAuthFromStorage(win: Window, fallbackEmail: string): string {
  const token = win.localStorage.getItem(AUTH_TOKEN_STORAGE_KEY);
  if (!token || token.trim().length === 0) {
    throw new Error('Token JWT ausente no localStorage após cy.login().');
  }
  cachedAuthToken = token;
  cachedAuthUser = parseStoredAuthUser(
    win.localStorage.getItem(AUTH_USER_STORAGE_KEY),
    fallbackEmail
  );
  return token;
}

Cypress.Commands.add('login', (email = getE2eEmail(), password = getE2ePassword()) => {
  cy.session(
    ['alumigest-auth', email, password],
    () => {
      if (isMockAuthEnabled()) {
        const mockUser = buildFallbackAuthUser(email);
        cachedAuthToken = MOCK_FALLBACK_TOKEN;
        cachedAuthUser = mockUser;
        cy.intercept('GET', '**/api/v1/auth/me', {
          statusCode: 200,
          body: mockUser,
        }).as('e2eMockVerifySession');
        cy.visit('/login', {
          log: false,
          onBeforeLoad(win) {
            applySessionToStorage(win, MOCK_FALLBACK_TOKEN, mockUser);
          },
        });
        cy.wait('@e2eMockVerifySession');
        cy.location('pathname').should('eq', '/orcamentos');
        return;
      }

      cy.request({
        method: 'POST',
        url: `${getApiUrl()}/auth/login`,
        body: { email, password },
        log: false,
      }).then((response) => {
        const token = cacheLoginResponse(response.body, email);
        const user = cachedAuthUser ?? buildFallbackAuthUser(email);
        cy.intercept('GET', '**/api/v1/auth/me').as('e2eVerifySession');
        cy.visit('/login', {
          log: false,
          onBeforeLoad(win) {
            applySessionToStorage(win, token, user);
          },
        });
        cy.wait('@e2eVerifySession').its('response.statusCode').should('eq', 200);
        cy.location('pathname').should('eq', '/orcamentos');
      });
    },
    {
      cacheAcrossSpecs: true,
      validate() {
        cy.getAllLocalStorage({ log: false }).then((storageMap) => {
          for (const originStorage of Object.values(storageMap)) {
            const rawToken = originStorage?.[AUTH_TOKEN_STORAGE_KEY];
            if (typeof rawToken === 'string' && rawToken.trim().length > 0) {
              cachedAuthToken = rawToken;
              const rawUser = originStorage?.[AUTH_USER_STORAGE_KEY];
              cachedAuthUser = parseStoredAuthUser(
                typeof rawUser === 'string' ? rawUser : null,
                email
              );
              return;
            }
          }
          cy.window({ log: false }).then((win) => {
            hydrateCachedAuthFromStorage(win, email);
          });
        });
      },
    }
  );
});

Cypress.Commands.add('logout', () => {
  cachedAuthToken = null;
  cachedAuthUser = null;
  cy.window({ log: false }).then((win) => {
    win.localStorage.removeItem(AUTH_TOKEN_STORAGE_KEY);
    win.localStorage.removeItem(AUTH_USER_STORAGE_KEY);
  });
  cy.then(() => {
    Cypress.session.clearAllSavedSessions();
  });
});

Cypress.Commands.overwrite('visit', (originalFn, urlOrOptions: unknown, maybeOptions?: Partial<Cypress.VisitOptions>) => {
  const isObjectCall = typeof urlOrOptions === 'object' && urlOrOptions !== null;
  const targetUrl = isObjectCall ? (urlOrOptions as Partial<Cypress.VisitOptions>).url : urlOrOptions;
  const baseOptions = isObjectCall
    ? { ...(urlOrOptions as Partial<Cypress.VisitOptions>) }
    : { ...maybeOptions };

  return cy.then(() => {
    const options: Partial<Cypress.VisitOptions> = { ...baseOptions };

    if (!isAutoAuthDisabled() && cachedAuthToken && !isLoginRouteTarget(targetUrl)) {
      const userOnBeforeLoad = options.onBeforeLoad;
      const tokenToInject = cachedAuthToken;
      const userToInject = cachedAuthUser ?? buildFallbackAuthUser();

      options.onBeforeLoad = (win: Cypress.AUTWindow) => {
        if (!win.localStorage.getItem(AUTH_TOKEN_STORAGE_KEY)) {
          applySessionToStorage(win, tokenToInject, userToInject);
        }
        if (userOnBeforeLoad) {
          userOnBeforeLoad(win);
        }
      };
    }

    if (isObjectCall) {
      return originalFn(options as Cypress.VisitOptions);
    }
    return originalFn(urlOrOptions as string, options);
  }) as unknown as Cypress.Chainable<Cypress.AUTWindow>;
});

Cypress.Commands.overwrite('request', (originalFn, ...args: unknown[]) => {
  const options = normalizeRequestOptions(args);
  const { cleanedHeaders, skipRequested } = stripSkipAutoAuthHeader(
    options.headers as Record<string, unknown> | undefined
  );
  const sanitizedOptions = skipRequested
    ? { ...options, headers: cleanedHeaders }
    : options;

  if (skipRequested || !shouldAttachAuthHeader(sanitizedOptions.url, cleanedHeaders)) {
    return originalFn(sanitizedOptions as Cypress.RequestOptions);
  }

  if (cachedAuthToken) {
    return originalFn({
      ...sanitizedOptions,
      headers: {
        ...sanitizedOptions.headers,
        Authorization: `Bearer ${cachedAuthToken}`,
      },
    } as Cypress.RequestOptions);
  }

  if (isMockAuthEnabled()) {
    cachedAuthToken = MOCK_FALLBACK_TOKEN;
    cachedAuthUser = buildFallbackAuthUser();
    return originalFn({
      ...sanitizedOptions,
      headers: {
        ...sanitizedOptions.headers,
        Authorization: `Bearer ${MOCK_FALLBACK_TOKEN}`,
      },
    } as Cypress.RequestOptions);
  }

  const email = getE2eEmail();
  return originalFn({
    method: 'POST',
    url: `${getApiUrl()}/auth/login`,
    body: {
      email,
      password: getE2ePassword(),
    },
    log: false,
  } as Cypress.RequestOptions).then((loginResponse) => {
    const token = cacheLoginResponse(loginResponse.body, email);
    return originalFn({
      ...sanitizedOptions,
      headers: {
        ...sanitizedOptions.headers,
        Authorization: `Bearer ${token}`,
      },
    } as Cypress.RequestOptions);
  });
});

beforeEach(() => {
  // Viewport ampliado para garantir que botões de ação das tabelas
  // não sejam cobertos pelo card do DashboardLayout em Electron headless
  cy.viewport(1600, 900);

  if (!isAutoAuthDisabled()) {
    cy.login();
  }

  if (isMockAuthEnabled() && !isAutoAuthDisabled()) {
    cy.intercept('GET', '**/api/v1/auth/me', (req) => {
      req.reply({
        statusCode: 200,
        body: cachedAuthUser ?? buildFallbackAuthUser(),
      });
    });
  }

  // Injeta Bearer JWT nas chamadas da aplicação sem interferir em mocks/aliases dos specs
  cy.intercept({ url: '**/api/**', middleware: true }, (req) => {
    const skipHeaderKey = Object.keys(req.headers).find(
      (key) => key.toLowerCase() === SKIP_AUTO_AUTH_HEADER
    );
    if (skipHeaderKey) {
      delete req.headers[skipHeaderKey];
      return;
    }
    if (
      !isAutoAuthDisabled() &&
      cachedAuthToken &&
      !req.url.includes('/auth/login') &&
      !req.headers.authorization
    ) {
      req.headers.authorization = `Bearer ${cachedAuthToken}`;
    }
  });

  // Evita que fontes externas bloqueiem o evento window.load em Electron headless
  cy.intercept('GET', 'https://fonts.googleapis.com/**', {
    statusCode: 200,
    headers: { 'content-type': 'text/css; charset=utf-8' },
    body: '',
  });
  cy.intercept('GET', 'https://fonts.gstatic.com/**', {
    statusCode: 200,
    headers: { 'content-type': 'font/woff2' },
    body: '',
  });
});

Cypress.Commands.add('selectRequiredMaterialsStep2', () => {
  cy.get('select[data-testid^="select-material-"]').should('have.length.at.least', 1);
  cy.get('select[data-testid^="select-material-"]').then(($selects) => {
    const total = $selects.length;
    for (let i = 0; i < total; i++) {
      cy.get('select[data-testid^="select-material-"]').eq(i).then(($select) => {
        const val = $select.val();
        const firstText = $select.find('option').eq(0).text();
        const needsSelection = !val && (firstText.includes('Selecione') || firstText.includes('Sem') || firstText.includes('Nenhuma'));
        if (needsSelection) {
          cy.wrap($select).find('option').should('have.length.greaterThan', 1);
          cy.get('select[data-testid^="select-material-"]').eq(i).then(($fresh) => {
            const firstRealVal = String($fresh.find('option').eq(1).val() || '');
            if (firstRealVal) {
              cy.wrap($fresh).scrollIntoView().select(firstRealVal, { force: true });
            }
          });
        }
      });
    }
  });
});

// ==========================================
// 1. COMANDO HIGHLIGHT
// ==========================================
Cypress.Commands.add('highlight', { prevSubject: 'element' }, (subject, durationMs = 1500) => {
  cy.wrap(subject).then(($el) => {
    const originalOutline = $el.css('outline');
    const originalBoxShadow = $el.css('box-shadow');$el.css({
      outline: '3px solid #0284c7',
      'box-shadow': '0 0 16px rgba(2, 132, 199, 0.8)',
      transition: 'all 0.3s ease',
    });
    
    setTimeout(() => {
      $el.css({
        outline: originalOutline,
        'box-shadow': originalBoxShadow,
      });
    }, durationMs);
  });
  return cy.wrap(subject);
});

// ==========================================
// 2. FUNÇÕES AUXILIARES PARA DADOS DINÂMICOS
// ==========================================
let uniqueCounter = 0;
const nextUniqueToken = () => {
  uniqueCounter += 1;
  const rand = Math.random().toString(36).slice(2, 6);
  return `${Date.now()}-${uniqueCounter}-${rand}`;
};

const generateUniqueString = (prefix: string) => `${prefix} ${nextUniqueToken()}`;
const getRandomEnum = (enumArray: any[]) => enumArray[Math.floor(Math.random() * enumArray.length)];
const generateRandomCPF = () => {
  uniqueCounter += 1;
  const counterDigits = String(uniqueCounter % 100).padStart(2, '0');
  const d = () => Math.floor(Math.random() * 10);
  return `${d()}${d()}${d()}.${d()}${d()}${d()}.${d()}${d()}${d()}-${counterDigits}`;
};
const generateRandomNCM = () => {
  return String(Math.floor(10000000 + Math.random() * 90000000));
};

// ==========================================
// 3. COMANDOS DE CRIAÇÃO E DELEÇÃO VIA API
// ==========================================

Cypress.Commands.add('deleteEntityAPI', (endpoint: string, id: string | number) => {
  // O cy.log entra ANTES da requisição para não misturar contexto assíncrono/síncrono
  cy.log(`Limpeza -> [${endpoint}/${id}]`);
  
  return cy.request({
    method: 'DELETE',
    url: `${getApiUrl()}/${endpoint}/${id}`,
    failOnStatusCode: false // não quebra o teste se a exclusão falhar
  });
});

Cypress.Commands.add('createClientAPI', (clientOverrides = {}) => {
  const personTypes = ['FISICA', 'JURIDICA'];
  const ufs = ['PB', 'SP', 'RJ', 'RN', 'PE', 'CE'];

  const dynamicClient = {
    nomeCompleto: generateUniqueString("Cliente Automação"),
    personType: getRandomEnum(personTypes),
    documento: generateRandomCPF(), 
    telefone: `(83) 9${Math.floor(1000 + Math.random() * 9000)}-${Math.floor(1000 + Math.random() * 9000)}`,
    email: `teste.e2e.${nextUniqueToken()}@alumigest.com`,
    cep: "58300-000",
    logradouro: "Rua Cypress",
    numero: String(Math.floor(Math.random() * 1000)),
    complemento: "Sala A",
    bairro: "Centro",
    cidade: "Joao Pessoa",
    uf: getRandomEnum(ufs),
    observacoes: "Gerado dinamicamente"
  };

  return cy.request({
    method: 'POST',
    url: `${getApiUrl()}/clients`, 
    body: { ...dynamicClient, ...clientOverrides },
    failOnStatusCode: false
  }).then((response) => {
    if (response.status !== 201) {
      throw new Error(`Falha ao criar cliente via API. Status: ${response.status}`);
    }
    return response;
  });
});

Cypress.Commands.add('createProductAPI', (productOverrides = {}) => {
  const templateTypes = ['SLIDING_DOOR_1F', 'SLIDING_DOOR_2F', 'SWING_DOOR_1F', 'AWNING_WINDOW_1F', 'FIXED_PANEL'];
  const dynamicProduct = {
    name: generateUniqueString("Esquadria E2E"),
    templateType: getRandomEnum(templateTypes),
    templateConfig: {
      profileMm: 25.0,
      aluminumColor: "Branco",
      glassColor: "Incolor",
      openingDirection: "LEFT_TO_RIGHT"
    },
    categoryRequirements: ["GLASS", "PROFILE", "HARDWARE"]
  };

  return cy.request({
    method: 'POST',
    url: `${getApiUrl()}/catalog/products`, 
    body: { ...dynamicProduct, ...productOverrides },
    failOnStatusCode: false
  }).then((response) => {
    if (response.status !== 201) throw new Error(`Falha ao criar produto via API.`);
    return response;
  });
});

Cypress.Commands.add('createGlassAPI', (glassOverrides = {}) => {
  const dynamicGlass = {
    name: generateUniqueString("Vidro Temperado E2E"),
    colorFinish: "Incolor",
    ncmCode: generateRandomNCM(),
    thicknessMm: 8.0,
    costPrice: 50.0,
    salePrice: 150.0,
    maxWidthMm: 2200.0,
    maxHeightMm: 3200.0,
    familyCode: "VIDROS_E2E"
  };

  return cy.request({
    method: 'POST',
    url: `${getApiUrl()}/catalog/glasses`, 
    body: { ...dynamicGlass, ...glassOverrides },
    failOnStatusCode: false
  }).then((response) => {
    if (response.status !== 201) throw new Error(`Falha API (Vidro)`);
    return response;
  });
});

Cypress.Commands.add('createAluminumProfileAPI', (profileOverrides = {}) => {
  const dynamicProfile = {
    name: generateUniqueString("Perfil E2E"),
    commercialReference: `REF-${nextUniqueToken()}`,
    commercialLine: "Suprema",
    ncmCode: generateRandomNCM(),
    colorFinish: "Branco",
    standardLengthM: 6.0,
    costPrice: 40.0,
    salePrice: 90.0,
    weight: 1.5,
    familyCode: "PERFIS_E2E",
    isHandle: false
  };

  return cy.request({
    method: 'POST',
    url: `${getApiUrl()}/catalog/aluminum-profiles`,
    body: { ...dynamicProfile, ...profileOverrides },
    failOnStatusCode: false
  }).then((response) => {
    if (response.status !== 201) throw new Error(`Falha API (Perfil)`);
    return response;
  });
});

Cypress.Commands.add('createHardwareAPI', (hardwareOverrides = {}) => {
  const dynamicHardware = {
    skuCode: `SKU-${nextUniqueToken()}`,
    name: generateUniqueString("Ferragem E2E"),
    unitMeasure: "UN", 
    calculationType: "UNIT", 
    costPrice: 10.0,
    salePrice: 35.0,
    ncmCode: generateRandomNCM(),
    familyCode: "FERRAGENS_E2E",
    isHandle: false
  };

  return cy.request({
    method: 'POST',
    url: `${getApiUrl()}/catalog/hardware`,
    body: { ...dynamicHardware, ...hardwareOverrides },
    failOnStatusCode: false
  }).then((response) => {
    if (response.status !== 201) throw new Error(`Falha API (Ferragem)`);
    return response;
  });
});