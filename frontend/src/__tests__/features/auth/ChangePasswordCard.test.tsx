import { describe, it, expect, beforeEach, vi } from 'vitest';
import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import toast from 'react-hot-toast';
import { ChangePasswordCard } from '@/features/auth/components/ChangePasswordCard';
import { authApi } from '@/features/auth/services/authApi';
import { getStoredToken } from '@/features/auth/services/authStorage';
import { SettingsPage } from '@/pages/SettingsPage';
import { renderWithProviders } from '@/test/test-utils';

vi.mock('@/features/settings/api/settingsApi', () => ({
  settingsApi: {
    getCompanySettings: vi.fn().mockResolvedValue({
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
    }),
    updateCompanySettings: vi.fn(),
  },
}));

vi.mock('react-hot-toast', () => ({
  default: {
    success: vi.fn(),
    error: vi.fn(),
  },
  Toaster: () => null,
}));

vi.mock('@/features/auth/services/authApi', () => ({
  authApi: {
    login: vi.fn(),
    getMe: vi.fn(),
    changePassword: vi.fn(),
  },
}));

describe('ChangePasswordCard & SettingsPage - [US-49.2]', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.clearAllMocks();
  });

  it('deve renderizar a aba Segurança da Conta ao selecioná-la em /configuracoes com os 3 campos de senha ocultos', async () => {
    const user = userEvent.setup();
    renderWithProviders(<SettingsPage />, { route: '/configuracoes' });

    const securityTab = screen.getByRole('tab', { name: /segurança da conta/i });
    await user.click(securityTab);

    expect(securityTab).toHaveAttribute('aria-selected', 'true');
    expect(screen.getByText(/segurança da conta \/ alterar senha/i)).toBeInTheDocument();
    expect(screen.getByTestId('current-password-input')).toHaveAttribute('type', 'password');
    expect(screen.getByTestId('new-password-input')).toHaveAttribute('type', 'password');
    expect(screen.getByTestId('confirm-new-password-input')).toHaveAttribute('type', 'password');
  });

  it('deve alternar a visibilidade de cada campo de senha de forma acessível e independente', async () => {
    const user = userEvent.setup();
    renderWithProviders(<ChangePasswordCard />);

    const currentInput = screen.getByTestId('current-password-input');
    const newInput = screen.getByTestId('new-password-input');
    const confirmInput = screen.getByTestId('confirm-new-password-input');

    const toggleCurrent = screen.getByTestId('toggle-current-password-visibility');
    const toggleNew = screen.getByTestId('toggle-new-password-visibility');
    const toggleConfirm = screen.getByTestId('toggle-confirm-password-visibility');

    expect(toggleCurrent).toHaveAttribute('aria-pressed', 'false');
    await user.click(toggleCurrent);
    expect(currentInput).toHaveAttribute('type', 'text');
    expect(toggleCurrent).toHaveAttribute('aria-pressed', 'true');
    expect(newInput).toHaveAttribute('type', 'password');

    await user.click(toggleNew);
    expect(newInput).toHaveAttribute('type', 'text');
    expect(toggleNew).toHaveAttribute('aria-pressed', 'true');

    await user.click(toggleConfirm);
    expect(confirmInput).toHaveAttribute('type', 'text');
    expect(toggleConfirm).toHaveAttribute('aria-pressed', 'true');

    await user.click(toggleCurrent);
    expect(currentInput).toHaveAttribute('type', 'password');
    expect(toggleCurrent).toHaveAttribute('aria-pressed', 'false');
  });

  it('deve bloquear envio com campos vazios ou apenas espaços exibindo erros Zod por campo', async () => {
    const user = userEvent.setup();
    renderWithProviders(<ChangePasswordCard />);

    await user.click(screen.getByTestId('change-password-submit-button'));

    expect(await screen.findByText('A senha atual é obrigatória')).toBeInTheDocument();
    expect(screen.getByText('A nova senha é obrigatória')).toBeInTheDocument();
    expect(screen.getByText('A confirmação da nova senha é obrigatória')).toBeInTheDocument();
    expect(authApi.changePassword).not.toHaveBeenCalled();

    // Apenas espaços em nova senha (alinhado ao @NotBlank do backend)
    await user.type(screen.getByTestId('current-password-input'), 'AlumiGest@2026');
    await user.type(screen.getByTestId('new-password-input'), '        ');
    await user.type(screen.getByTestId('confirm-new-password-input'), '        ');
    await user.click(screen.getByTestId('change-password-submit-button'));

    expect(await screen.findByText('A nova senha é obrigatória')).toBeInTheDocument();
    expect(authApi.changePassword).not.toHaveBeenCalled();
  });

  it('deve bloquear nova senha menor que 8 caracteres, idêntica à atual ou com confirmação divergente', async () => {
    const user = userEvent.setup();
    renderWithProviders(<ChangePasswordCard />);

    // 1. Menor que 8 caracteres
    await user.type(screen.getByTestId('current-password-input'), 'AlumiGest@2026');
    await user.type(screen.getByTestId('new-password-input'), '1234567');
    await user.type(screen.getByTestId('confirm-new-password-input'), '1234567');
    await user.click(screen.getByTestId('change-password-submit-button'));

    expect(
      await screen.findByText('A nova senha deve ter no mínimo 8 caracteres')
    ).toBeInTheDocument();
    expect(authApi.changePassword).not.toHaveBeenCalled();

    // 2. Idêntica à senha atual
    await user.clear(screen.getByTestId('new-password-input'));
    await user.clear(screen.getByTestId('confirm-new-password-input'));
    await user.type(screen.getByTestId('new-password-input'), 'AlumiGest@2026');
    await user.type(screen.getByTestId('confirm-new-password-input'), 'AlumiGest@2026');
    await user.click(screen.getByTestId('change-password-submit-button'));

    expect(
      await screen.findByText('A nova senha deve ser diferente da senha atual.')
    ).toBeInTheDocument();
    expect(authApi.changePassword).not.toHaveBeenCalled();

    // 3. Confirmação divergente
    await user.clear(screen.getByTestId('new-password-input'));
    await user.clear(screen.getByTestId('confirm-new-password-input'));
    await user.type(screen.getByTestId('new-password-input'), 'NovaSenha@2026');
    await user.type(screen.getByTestId('confirm-new-password-input'), 'OutraSenha@2026');
    await user.click(screen.getByTestId('change-password-submit-button'));

    expect(
      await screen.findByText('A confirmação da nova senha não confere.')
    ).toBeInTheDocument();
    expect(authApi.changePassword).not.toHaveBeenCalled();
  });

  it('deve chamar PUT /auth/password, rotacionar o token da sessão, limpar os inputs e exibir toast de sucesso', async () => {
    const user = userEvent.setup();
    vi.mocked(authApi.changePassword).mockResolvedValueOnce({
      message: 'Senha alterada com sucesso.',
      updatedAt: '2026-12-04T19:00:00Z',
      token: 'rotated-fresh-jwt-token',
      tokenType: 'Bearer',
      expiresIn: 28800,
    });

    renderWithProviders(<ChangePasswordCard />);
    expect(getStoredToken()).toBe('test-jwt-token');

    await user.click(screen.getByTestId('toggle-new-password-visibility'));
    expect(screen.getByTestId('new-password-input')).toHaveAttribute('type', 'text');

    await user.type(screen.getByTestId('current-password-input'), 'AlumiGest@2026');
    await user.type(screen.getByTestId('new-password-input'), 'NovaSenha@2026');
    await user.type(screen.getByTestId('confirm-new-password-input'), 'NovaSenha@2026');
    await user.click(screen.getByTestId('change-password-submit-button'));

    await waitFor(() => {
      expect(authApi.changePassword).toHaveBeenCalledWith({
        currentPassword: 'AlumiGest@2026',
        newPassword: 'NovaSenha@2026',
        confirmNewPassword: 'NovaSenha@2026',
      });
    });

    expect(getStoredToken()).toBe('rotated-fresh-jwt-token');
    expect(toast.success).toHaveBeenCalledWith('Senha alterada com sucesso.');
    expect(screen.getByTestId('current-password-input')).toHaveValue('');
    expect(screen.getByTestId('new-password-input')).toHaveValue('');
    expect(screen.getByTestId('confirm-new-password-input')).toHaveValue('');
    expect(screen.getByTestId('new-password-input')).toHaveAttribute('type', 'password');
  });

  it('deve mapear erro 422 de senha atual incorreta para o campo sem derrubar a sessão ativa', async () => {
    const user = userEvent.setup();

    const axiosError = new AxiosError('Unprocessable Entity', 'ERR_BAD_REQUEST', undefined, undefined, {
      status: 422,
      statusText: 'Unprocessable Entity',
      headers: new AxiosHeaders(),
      config: { headers: new AxiosHeaders() },
      data: {
        status: 422,
        message: 'A senha atual informada está incorreta.',
      },
    });

    vi.mocked(authApi.changePassword).mockRejectedValueOnce(axiosError);

    renderWithProviders(<ChangePasswordCard />);

    await user.type(screen.getByTestId('current-password-input'), 'SenhaErrada@123');
    await user.type(screen.getByTestId('new-password-input'), 'NovaSenha@2026');
    await user.type(screen.getByTestId('confirm-new-password-input'), 'NovaSenha@2026');
    await user.click(screen.getByTestId('change-password-submit-button'));

    expect(await screen.findByText('A senha atual informada está incorreta.')).toBeInTheDocument();
    expect(screen.queryByTestId('change-password-error-alert')).not.toBeInTheDocument();
    expect(toast.error).toHaveBeenCalledWith('A senha atual informada está incorreta.');
    expect(getStoredToken()).toBe('test-jwt-token');
  });

  it('deve mapear erros HTTP 400 retornados no mapa errors do backend para os respectivos campos', async () => {
    const user = userEvent.setup();

    const axiosError = new AxiosError('Bad Request', 'ERR_BAD_REQUEST', undefined, undefined, {
      status: 400,
      statusText: 'Bad Request',
      headers: new AxiosHeaders(),
      config: { headers: new AxiosHeaders() },
      data: {
        status: 400,
        message: 'Erro de validação',
        errors: {
          currentPassword: 'A senha atual não confere com a cadastrada.',
          newPassword: 'A nova senha não atende aos requisitos.',
        },
      },
    });

    vi.mocked(authApi.changePassword).mockRejectedValueOnce(axiosError);

    renderWithProviders(<ChangePasswordCard />);

    await user.type(screen.getByTestId('current-password-input'), 'AlumiGest@2026');
    await user.type(screen.getByTestId('new-password-input'), 'NovaSenha@2026');
    await user.type(screen.getByTestId('confirm-new-password-input'), 'NovaSenha@2026');
    await user.click(screen.getByTestId('change-password-submit-button'));

    expect(
      await screen.findByText('A senha atual não confere com a cadastrada.')
    ).toBeInTheDocument();
    expect(screen.getByText('A nova senha não atende aos requisitos.')).toBeInTheDocument();
    expect(screen.queryByTestId('change-password-error-alert')).not.toBeInTheDocument();
  });

  it('deve mapear erros HTTP 400 retornados em validationErrors do Spring Boot para o campo sem derrubar a sessão ativa', async () => {
    const user = userEvent.setup();

    const axiosError = new AxiosError('Bad Request', 'ERR_BAD_REQUEST', undefined, undefined, {
      status: 400,
      statusText: 'Bad Request',
      headers: new AxiosHeaders(),
      config: { headers: new AxiosHeaders() },
      data: {
        status: 400,
        message: 'Erro de validação nos campos informados.',
        validationErrors: [
          {
            field: 'newPassword',
            message: 'A nova senha deve atender à política de segurança do servidor.',
          },
        ],
      },
    });

    vi.mocked(authApi.changePassword).mockRejectedValueOnce(axiosError);

    renderWithProviders(<ChangePasswordCard />);

    await user.type(screen.getByTestId('current-password-input'), 'AlumiGest@2026');
    await user.type(screen.getByTestId('new-password-input'), 'NovaSenha@2026');
    await user.type(screen.getByTestId('confirm-new-password-input'), 'NovaSenha@2026');
    await user.click(screen.getByTestId('change-password-submit-button'));

    expect(
      await screen.findByText('A nova senha deve atender à política de segurança do servidor.')
    ).toBeInTheDocument();
    expect(screen.queryByTestId('change-password-error-alert')).not.toBeInTheDocument();
    expect(toast.error).toHaveBeenCalledWith(
      'A nova senha deve atender à política de segurança do servidor.'
    );
    expect(getStoredToken()).toBe('test-jwt-token');
  });

  it('deve mapear explicitamente newPasswordConfirmed para confirmNewPassword em resposta 400 multi-erro', async () => {
    const user = userEvent.setup();

    const axiosError = new AxiosError('Bad Request', 'ERR_BAD_REQUEST', undefined, undefined, {
      status: 400,
      statusText: 'Bad Request',
      headers: new AxiosHeaders(),
      config: { headers: new AxiosHeaders() },
      data: {
        status: 400,
        message: 'Erro de validação nos campos informados',
        validationErrors: [
          {
            field: 'newPassword',
            message: 'A nova senha deve ter no máximo 72 bytes',
          },
          {
            field: 'newPasswordConfirmed',
            message: 'A confirmação da nova senha não confere',
          },
        ],
      },
    });

    vi.mocked(authApi.changePassword).mockRejectedValueOnce(axiosError);

    renderWithProviders(<ChangePasswordCard />);

    await user.type(screen.getByTestId('current-password-input'), 'AlumiGest@2026');
    await user.type(screen.getByTestId('new-password-input'), 'NovaSenha@2026');
    await user.type(screen.getByTestId('confirm-new-password-input'), 'NovaSenha@2026');
    await user.click(screen.getByTestId('change-password-submit-button'));

    expect(
      await screen.findByText('A nova senha deve ter no máximo 72 bytes')
    ).toBeInTheDocument();
    expect(screen.getByText('A confirmação da nova senha não confere')).toBeInTheDocument();
    expect(screen.getByTestId('new-password-input')).toHaveAttribute('aria-invalid', 'true');
    expect(screen.getByTestId('confirm-new-password-input')).toHaveAttribute(
      'aria-invalid',
      'true'
    );
    expect(screen.queryByTestId('change-password-error-alert')).not.toBeInTheDocument();
    expect(getStoredToken()).toBe('test-jwt-token');
  });

  it('deve exibir alerta inline em erro de rede (sem response) e limpar o alerta ao digitar novamente', async () => {
    const user = userEvent.setup();

    const networkError = new AxiosError('Network Error', 'ERR_NETWORK');
    vi.mocked(authApi.changePassword).mockRejectedValueOnce(networkError);

    renderWithProviders(<ChangePasswordCard />);

    await user.type(screen.getByTestId('current-password-input'), 'AlumiGest@2026');
    await user.type(screen.getByTestId('new-password-input'), 'NovaSenha@2026');
    await user.type(screen.getByTestId('confirm-new-password-input'), 'NovaSenha@2026');
    await user.click(screen.getByTestId('change-password-submit-button'));

    const alert = await screen.findByTestId('change-password-error-alert');
    expect(alert).toHaveTextContent(
      'Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.'
    );
    expect(toast.error).toHaveBeenCalledWith(
      'Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.'
    );

    await user.type(screen.getByTestId('current-password-input'), '1');
    await waitFor(() => {
      expect(screen.queryByTestId('change-password-error-alert')).not.toBeInTheDocument();
    });
  });
});
