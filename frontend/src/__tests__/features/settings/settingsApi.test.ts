import { describe, it, expect, beforeEach, afterEach } from 'vitest';
import MockAdapter from 'axios-mock-adapter';
import { api } from '@/lib/api';
import { settingsApi } from '@/features/settings/api/settingsApi';
import type { CompanySettings, CompanySettingsRequest } from '@/features/settings/types/settingsTypes';

const SAMPLE_SETTINGS: CompanySettings = {
  id: '00000000-0000-0000-0000-000000000001',
  companyName: 'Alumiportas LTDA',
  tradeName: 'Alumiportas Esquadrias e Vidros',
  cnpj: '11.222.333/0001-81',
  stateRegistration: 'Isento',
  phone: '(83) 99999-9999',
  email: 'contato@alumiportas.com.br',
  zipCode: '58800-000',
  address: 'Rua Principal, 100 - Centro',
  cityState: 'Sousa - PB',
  updatedAt: '2026-11-26T15:30:00Z',
};

describe('settingsApi (US-50.2)', () => {
  let mock: MockAdapter;

  beforeEach(() => {
    mock = new MockAdapter(api);
  });

  afterEach(() => {
    mock.restore();
  });

  it('deve consultar GET /settings/company e preservar DTO direto sem wrapper ApiResponse', async () => {
    const controller = new AbortController();
    let capturedSignal: unknown;

    mock.onGet('/settings/company').reply((config) => {
      capturedSignal = config.signal;
      return [200, SAMPLE_SETTINGS];
    });

    const result = await settingsApi.getCompanySettings(controller.signal);

    expect(result).toEqual(SAMPLE_SETTINGS);
    expect(capturedSignal).toBe(controller.signal);
  });

  it('deve suportar resposta envelopada em ApiResponse e campos opcionais nulos', async () => {
    const fallbackSettings: CompanySettings = {
      ...SAMPLE_SETTINGS,
      stateRegistration: null,
      email: null,
      zipCode: null,
      updatedAt: null,
    };

    mock.onGet('/settings/company').reply(200, {
      success: true,
      message: 'OK',
      data: fallbackSettings,
    });

    const result = await settingsApi.getCompanySettings();

    expect(result).toEqual(fallbackSettings);
  });

  it('deve enviar PUT /settings/company com o payload completo e retornar os dados normalizados', async () => {
    const payload: CompanySettingsRequest = {
      companyName: 'Alumiportas LTDA',
      tradeName: 'AlumiGest Premium',
      cnpj: '11.222.333/0001-81',
      stateRegistration: '',
      phone: '(83) 98888-7777',
      email: '',
      zipCode: '',
      address: 'Av. Brasil, 250 - Industrial',
      cityState: 'Sousa - PB',
    };

    const serverResponse: CompanySettings = {
      ...SAMPLE_SETTINGS,
      tradeName: 'AlumiGest Premium',
      stateRegistration: null,
      phone: '(83) 98888-7777',
      email: null,
      zipCode: null,
      address: 'Av. Brasil, 250 - Industrial',
    };

    mock.onPut('/settings/company', payload).reply(200, serverResponse);

    const result = await settingsApi.updateCompanySettings(payload);

    expect(result).toEqual(serverResponse);
  });

  it('deve propagar erro HTTP 400 do backend ao atualizar configurações inválidas', async () => {
    mock.onPut('/settings/company').reply(400, {
      status: 400,
      error: 'Bad Request',
      message: 'Erro de validação nos campos informados',
      validationErrors: [{ field: 'cnpj', message: 'CNPJ inválido' }],
    });

    await expect(
      settingsApi.updateCompanySettings({
        companyName: 'Alumiportas LTDA',
        tradeName: 'Alumiportas',
        cnpj: '11.222.333/0001-99',
        phone: '(83) 99999-9999',
        address: 'Rua Principal, 100',
        cityState: 'Sousa - PB',
      })
    ).rejects.toThrow();
  });
});
