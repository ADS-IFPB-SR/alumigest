import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { AxiosError, type AxiosResponse } from 'axios';
import toast from 'react-hot-toast';
import { SettingsPage } from '@/pages/SettingsPage';
import { settingsApi, type CompanySettings } from '@/features/settings';

vi.mock('@/features/settings/api/settingsApi', () => ({
  settingsApi: {
    getCompanySettings: vi.fn(),
    updateCompanySettings: vi.fn(),
  },
}));

vi.mock('react-hot-toast', () => ({
  default: {
    success: vi.fn(),
    error: vi.fn(),
  },
}));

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

function renderSettingsPage() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
    },
  });

  return render(
    <QueryClientProvider client={queryClient}>
      <SettingsPage />
    </QueryClientProvider>
  );
}

describe('SettingsPage (US-50.2)', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(settingsApi.getCompanySettings).mockResolvedValue(SAMPLE_SETTINGS);
    vi.mocked(settingsApi.updateCompanySettings).mockImplementation(async (payload) => ({
      ...SAMPLE_SETTINGS,
      ...payload,
    }));
  });

  it('deve exibir indicador de carregamento e depois preencher o formulário e o preview A4', async () => {
    let resolveFetch!: (value: CompanySettings) => void;
    vi.mocked(settingsApi.getCompanySettings).mockImplementationOnce(
      () =>
        new Promise<CompanySettings>((resolve) => {
          resolveFetch = resolve;
        })
    );

    renderSettingsPage();

    expect(screen.getByTestId('settings-loading')).toBeInTheDocument();

    resolveFetch(SAMPLE_SETTINGS);

    expect(await screen.findByDisplayValue('Alumiportas LTDA')).toBeInTheDocument();
    expect(screen.getByTestId('preview-trade-name')).toHaveTextContent(
      'Alumiportas Esquadrias e Vidros'
    );
    expect(screen.getByTestId('preview-tax-ids')).toHaveTextContent(
      'CNPJ: 11.222.333/0001-81 | IE: Isento'
    );
    expect(screen.getByTestId('preview-address')).toHaveTextContent(
      'Rua Principal, 100 - Centro • Sousa - PB • CEP 58800-000'
    );
    expect(screen.getByText(/Última atualização:/i)).toBeInTheDocument();
  });

  it('deve aplicar máscaras em tempo real, refletir no preview e permitir descartar alterações', async () => {
    const user = userEvent.setup();
    renderSettingsPage();

    await screen.findByDisplayValue('Alumiportas LTDA');

    const discardButton = screen.getByRole('button', { name: /Descartar alterações/i });
    expect(discardButton).toBeDisabled();

    const tradeNameInput = screen.getByPlaceholderText('Ex: Alumiportas Esquadrias e Vidros');
    await user.clear(tradeNameInput);
    await user.type(tradeNameInput, 'AlumiGest Esquadrias Premium');

    expect(screen.getByTestId('preview-trade-name')).toHaveTextContent(
      'AlumiGest Esquadrias Premium'
    );

    const phoneInput = screen.getByPlaceholderText('(83) 99999-9999');
    fireEvent.change(phoneInput, { target: { value: '+55 (83) 98888-7777' } });

    expect(phoneInput).toHaveValue('(83) 98888-7777');
    expect(screen.getByTestId('preview-phone')).toHaveTextContent('(83) 98888-7777');

    const zipCodeInput = screen.getByPlaceholderText('00000-000');
    fireEvent.change(zipCodeInput, { target: { value: '58805123' } });
    expect(zipCodeInput).toHaveValue('58805-123');

    expect(discardButton).toBeEnabled();
    await user.click(discardButton);

    expect(tradeNameInput).toHaveValue('Alumiportas Esquadrias e Vidros');
    expect(phoneInput).toHaveValue('(83) 99999-9999');
    expect(zipCodeInput).toHaveValue('58800-000');
    expect(discardButton).toBeDisabled();
  });

  it('deve bloquear envio para CNPJ, e-mail, CEP e textos curtos inválidos', async () => {
    renderSettingsPage();

    await screen.findByDisplayValue('Alumiportas LTDA');

    fireEvent.change(screen.getByPlaceholderText('Ex: Alumiportas LTDA'), {
      target: { value: 'A' },
    });
    fireEvent.change(screen.getByPlaceholderText('00.000.000/0000-00'), {
      target: { value: '11222333000199' },
    });
    fireEvent.change(screen.getByPlaceholderText('contato@empresa.com.br'), {
      target: { value: 'a@b..c' },
    });
    fireEvent.change(screen.getByPlaceholderText('00000-000'), {
      target: { value: '5880' },
    });

    fireEvent.click(screen.getByRole('button', { name: /Salvar Dados da Empresa/i }));

    expect(await screen.findByText(/pelo menos 2 caracteres/i)).toBeInTheDocument();
    expect(screen.getByText(/CNPJ inválido/i)).toBeInTheDocument();
    expect(screen.getByText(/E-mail inválido/i)).toBeInTheDocument();
    expect(screen.getByText(/CEP inválido/i)).toBeInTheDocument();
    expect(settingsApi.updateCompanySettings).not.toHaveBeenCalled();
  });

  it('deve exibir estado Salvando, enviar PUT com opcionais limpos e disparar toast de sucesso', async () => {
    const user = userEvent.setup();
    let resolveUpdate!: (value: CompanySettings) => void;
    vi.mocked(settingsApi.updateCompanySettings).mockImplementationOnce(
      () =>
        new Promise<CompanySettings>((resolve) => {
          resolveUpdate = resolve;
        })
    );

    renderSettingsPage();

    await screen.findByDisplayValue('Alumiportas LTDA');

    const addressInput = screen.getByPlaceholderText('Ex: Rua Principal, 100 - Centro');
    const ieInput = screen.getByPlaceholderText('Ex: Isento ou número da IE');
    const emailInput = screen.getByPlaceholderText('contato@empresa.com.br');
    const zipInput = screen.getByPlaceholderText('00000-000');

    await user.clear(addressInput);
    await user.type(addressInput, 'Av. Brasil, 250 - Industrial');
    await user.clear(ieInput);
    await user.clear(emailInput);
    await user.clear(zipInput);

    expect(screen.getByTestId('preview-tax-ids')).toHaveTextContent('CNPJ: 11.222.333/0001-81');
    expect(screen.getByTestId('preview-tax-ids')).not.toHaveTextContent('IE:');
    expect(screen.queryByTestId('preview-email')).not.toBeInTheDocument();
    expect(screen.getByTestId('preview-address')).toHaveTextContent(
      'Av. Brasil, 250 - Industrial • Sousa - PB'
    );

    await user.click(screen.getByRole('button', { name: /Salvar Dados da Empresa/i }));

    expect(await screen.findByRole('button', { name: /Salvando\.\.\./i })).toBeDisabled();

    await waitFor(() => {
      expect(settingsApi.updateCompanySettings).toHaveBeenCalledWith(
        expect.objectContaining({
          companyName: 'Alumiportas LTDA',
          cnpj: '11.222.333/0001-81',
          stateRegistration: '',
          email: '',
          zipCode: '',
          address: 'Av. Brasil, 250 - Industrial',
        })
      );
    });

    resolveUpdate({
      ...SAMPLE_SETTINGS,
      stateRegistration: null,
      email: null,
      zipCode: null,
      address: 'Av. Brasil, 250 - Industrial',
    });

    await waitFor(() => {
      expect(toast.success).toHaveBeenCalledWith('Dados da empresa atualizados com sucesso!');
    });
  });

  it('deve agregar múltiplos validationErrors em HTTP 400 e tratar erro HTTP 500 ao salvar', async () => {
    const validationError = new AxiosError('Bad Request');
    validationError.response = {
      status: 400,
      data: {
        message: 'Erro de validação nos campos informados',
        validationErrors: [
          { field: 'companyName', message: 'A razão social deve ter entre 2 e 150 caracteres' },
          { field: 'cnpj', message: 'CNPJ inválido' },
        ],
      },
    } as AxiosResponse;

    const serverError = new AxiosError('Internal Server Error');
    serverError.response = {
      status: 500,
      data: {
        message: 'Erro interno no servidor ao salvar dados',
      },
    } as AxiosResponse;

    vi.mocked(settingsApi.updateCompanySettings)
      .mockRejectedValueOnce(validationError)
      .mockRejectedValueOnce(serverError);

    renderSettingsPage();

    await screen.findByDisplayValue('Alumiportas LTDA');

    const saveButton = screen.getByRole('button', { name: /Salvar Dados da Empresa/i });
    fireEvent.click(saveButton);

    await waitFor(() => {
      expect(toast.error).toHaveBeenCalledWith(
        'A razão social deve ter entre 2 e 150 caracteres; CNPJ inválido'
      );
    });

    fireEvent.click(saveButton);

    await waitFor(() => {
      expect(toast.error).toHaveBeenCalledWith('Erro interno no servidor ao salvar dados');
    });
  });

  it('deve exibir fallback ALUMI caso a imagem da logomarca falhe ao carregar', async () => {
    renderSettingsPage();

    const logoImage = await screen.findByRole('img', {
      name: /Logomarca oficial da empresa/i,
    });
    fireEvent.error(logoImage);

    expect(screen.getByText('ALUMI')).toBeInTheDocument();
  });

  it('deve exibir banner de erro acessível com retry quando a consulta falhar', async () => {
    vi.mocked(settingsApi.getCompanySettings).mockRejectedValueOnce(
      new Error('Falha de rede')
    );

    renderSettingsPage();

    const errorBanner = await screen.findByRole('alert');
    expect(errorBanner).toHaveAttribute('data-testid', 'settings-error-banner');

    vi.mocked(settingsApi.getCompanySettings).mockResolvedValueOnce(SAMPLE_SETTINGS);
    fireEvent.click(screen.getByRole('button', { name: /Tentar novamente/i }));

    expect(await screen.findByDisplayValue('Alumiportas LTDA')).toBeInTheDocument();
  });

  it('deve alternar para a aba de Segurança da Conta por clique e navegação por teclado', async () => {
    const user = userEvent.setup();
    renderSettingsPage();

    await screen.findByDisplayValue('Alumiportas LTDA');

    const companyTab = screen.getByRole('tab', { name: /Dados da Empresa/i });
    const securityTab = screen.getByRole('tab', { name: /Segurança da Conta/i });

    await user.click(securityTab);
    expect(securityTab).toHaveAttribute('aria-selected', 'true');
    expect(screen.getByRole('tabpanel', { name: /Segurança da Conta/i })).toBeInTheDocument();
    expect(screen.getByTestId('settings-security-section')).toBeInTheDocument();
    expect(screen.getByTestId('change-password-card')).toBeInTheDocument();

    fireEvent.keyDown(securityTab, { key: 'Escape' });
    expect(securityTab).toHaveAttribute('aria-selected', 'true');

    fireEvent.keyDown(securityTab, { key: 'ArrowLeft' });
    expect(companyTab).toHaveAttribute('aria-selected', 'true');
    expect(screen.getByRole('tabpanel', { name: /Dados da Empresa/i })).toBeInTheDocument();

    fireEvent.keyDown(companyTab, { key: 'End' });
    expect(securityTab).toHaveAttribute('aria-selected', 'true');

    fireEvent.keyDown(securityTab, { key: 'Home' });
    expect(companyTab).toHaveAttribute('aria-selected', 'true');

    fireEvent.keyDown(companyTab, { key: 'ArrowRight' });
    expect(securityTab).toHaveAttribute('aria-selected', 'true');
  });
});
