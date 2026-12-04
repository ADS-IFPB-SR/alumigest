import { useState } from 'react';
import { useForm, type UseFormSetError } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { isAxiosError } from 'axios';
import toast from 'react-hot-toast';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { useOptionalAuth } from '@/features/auth/hooks/useAuth';
import {
  changePasswordSchema,
  type ChangePasswordFormValues,
} from '@/features/auth/schemas/authSchema';
import { authApi } from '@/features/auth/services/authApi';
import { parseApiError, type ApiErrorResponse } from '@/utils/error';

const DEFAULT_ERROR_MESSAGE = 'Não foi possível alterar a senha. Tente novamente.';
const NETWORK_ERROR_MESSAGE =
  'Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.';

type PasswordField = 'currentPassword' | 'newPassword' | 'confirmNewPassword';

const FIELD_ALIAS_MAP: Readonly<Record<string, PasswordField>> = {
  currentPassword: 'currentPassword',
  newPassword: 'newPassword',
  confirmNewPassword: 'confirmNewPassword',
  newPasswordConfirmed: 'confirmNewPassword',
};

const VALIDATION_ERROR_STATUSES = new Set([400, 422]);

const BUSINESS_ERROR_RULES: ReadonlyArray<{
  readonly pattern: RegExp;
  readonly field: PasswordField;
}> = [
  { pattern: /incorreta/i, field: 'currentPassword' },
  { pattern: /diferente da senha atual/i, field: 'newPassword' },
  { pattern: /confirmação|não confere/i, field: 'confirmNewPassword' },
];

function resolvePasswordField(field: string): PasswordField | null {
  return Object.hasOwn(FIELD_ALIAS_MAP, field) ? FIELD_ALIAS_MAP[field] : null;
}

function toPasswordFieldEntry(field: string, message: unknown): [PasswordField, string] | null {
  const mappedField = resolvePasswordField(field);
  if (!mappedField || typeof message !== 'string' || message.length === 0) {
    return null;
  }
  return [mappedField, message];
}

function extractStructuredFieldErrors(data?: ApiErrorResponse): Array<[PasswordField, string]> {
  const fromValidationErrors = (data?.validationErrors ?? []).map((item) =>
    toPasswordFieldEntry(item.field, item.message)
  );
  const fromLegacyMap = Object.entries(data?.errors ?? {}).map(([field, fieldMessage]) =>
    toPasswordFieldEntry(field, fieldMessage)
  );

  return [...fromValidationErrors, ...fromLegacyMap].filter(
    (entry): entry is [PasswordField, string] => entry !== null
  );
}

function inferFieldFromBusinessMessage(message: string): PasswordField | null {
  return BUSINESS_ERROR_RULES.find((rule) => rule.pattern.test(message))?.field ?? null;
}

function applyStructuredFieldErrors(
  data: ApiErrorResponse | undefined,
  setError: UseFormSetError<ChangePasswordFormValues>
): boolean {
  const fieldErrors = extractStructuredFieldErrors(data);
  if (fieldErrors.length === 0) {
    return false;
  }
  fieldErrors.forEach(([field, fieldMessage]) => {
    setError(field, { type: 'server', message: fieldMessage });
  });
  return true;
}

function mapApiErrorsToFields(
  error: unknown,
  message: string,
  setError: UseFormSetError<ChangePasswordFormValues>
): boolean {
  if (!isAxiosError(error) || !error.response) {
    return false;
  }

  const data = error.response.data as ApiErrorResponse | undefined;
  if (applyStructuredFieldErrors(data, setError)) {
    return true;
  }

  const inferredField = inferFieldFromBusinessMessage(message);
  if (VALIDATION_ERROR_STATUSES.has(error.response.status) && inferredField) {
    setError(inferredField, { type: 'server', message });
    return true;
  }

  return false;
}

function resolveSubmitErrorMessage(error: unknown): string {
  if (isAxiosError(error) && !error.response) {
    return NETWORK_ERROR_MESSAGE;
  }
  return parseApiError(error, DEFAULT_ERROR_MESSAGE);
}

interface PasswordVisibilityButtonProps {
  readonly isVisible: boolean;
  readonly fieldLabel: string;
  readonly testId: string;
  readonly onToggle: () => void;
}

function PasswordVisibilityButton({
  isVisible,
  fieldLabel,
  testId,
  onToggle,
}: PasswordVisibilityButtonProps) {
  return (
    <button
      type="button"
      data-testid={testId}
      onClick={onToggle}
      aria-label={isVisible ? `Ocultar ${fieldLabel}` : `Mostrar ${fieldLabel}`}
      aria-pressed={isVisible}
      className="p-1 rounded-sm text-on-surface-variant hover:text-on-surface transition-colors flex items-center justify-center cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary"
    >
      <span aria-hidden="true" className="material-symbols-outlined text-[18px]">
        {isVisible ? 'visibility_off' : 'visibility'}
      </span>
    </button>
  );
}

/**
 * Card com formulário de alteração de senha da conta autenticada (US-49.2).
 * Conecta-se a `PUT /api/v1/auth/password` mantendo a sessão ativa em caso de erro de validação.
 */
export function ChangePasswordCard() {
  const auth = useOptionalAuth();
  const [showCurrentPassword, setShowCurrentPassword] = useState(false);
  const [showNewPassword, setShowNewPassword] = useState(false);
  const [showConfirmNewPassword, setShowConfirmNewPassword] = useState(false);
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<ChangePasswordFormValues>({
    resolver: zodResolver(changePasswordSchema),
    defaultValues: {
      currentPassword: '',
      newPassword: '',
      confirmNewPassword: '',
    },
  });

  const onSubmit = async (values: ChangePasswordFormValues) => {
    setServerError(null);
    try {
      const response = await authApi.changePassword({
        currentPassword: values.currentPassword,
        newPassword: values.newPassword,
        confirmNewPassword: values.confirmNewPassword,
      });
      if (response?.token) {
        auth?.updateSessionToken(response.token);
      }
      reset({
        currentPassword: '',
        newPassword: '',
        confirmNewPassword: '',
      });
      setShowCurrentPassword(false);
      setShowNewPassword(false);
      setShowConfirmNewPassword(false);
      toast.success(response?.message || 'Senha alterada com sucesso!');
    } catch (error) {
      const message = resolveSubmitErrorMessage(error);
      const mappedToField = mapApiErrorsToFields(error, message, setError);
      if (!mappedToField) {
        setServerError(message);
      }

      toast.error(message);
    }
  };

  return (
    <div
      data-testid="change-password-card"
      className="rounded-xl border border-outline-variant bg-surface-container-lowest dark:bg-surface-container-low p-md sm:p-lg shadow-sm space-y-md max-w-2xl"
    >
      <div className="flex items-start gap-sm border-b border-outline-variant pb-md">
        <div className="w-10 h-10 rounded-lg bg-primary/10 text-primary flex items-center justify-center shrink-0">
          <span aria-hidden="true" className="material-symbols-outlined text-[22px]">
            shield_lock
          </span>
        </div>
        <div>
          <h3 className="font-headline text-base sm:text-lg font-bold text-on-surface">
            Segurança da Conta / Alterar Senha
          </h3>
          <p className="font-body text-xs sm:text-sm text-secondary mt-xs">
            Informe sua senha atual e defina uma nova senha com no mínimo 8 caracteres.
          </p>
        </div>
      </div>

      {serverError && (
        <div
          role="alert"
          data-testid="change-password-error-alert"
          className="px-sm py-sm rounded-md bg-error-container text-on-error-container border border-[color-mix(in_srgb,var(--color-error)_30%,transparent)] flex items-center gap-sm text-xs sm:text-sm"
        >
          <span aria-hidden="true" className="material-symbols-outlined text-[18px] shrink-0">
            error
          </span>
          <span>{serverError}</span>
        </div>
      )}

      <form
        onSubmit={(event) => {
          void handleSubmit(onSubmit)(event);
        }}
        onChange={() => {
          if (serverError) {
            setServerError(null);
          }
        }}
        noValidate
        className="flex flex-col gap-md"
      >
        <Input
          id="change-password-current"
          data-testid="current-password-input"
          label="Senha Atual"
          type={showCurrentPassword ? 'text' : 'password'}
          autoComplete="current-password"
          placeholder="Digite sua senha atual"
          required
          aria-invalid={Boolean(errors.currentPassword)}
          error={errors.currentPassword?.message}
          endAdornment={
            <PasswordVisibilityButton
              isVisible={showCurrentPassword}
              fieldLabel="senha atual"
              testId="toggle-current-password-visibility"
              onToggle={() => setShowCurrentPassword((prev) => !prev)}
            />
          }
          {...register('currentPassword')}
        />

        <Input
          id="change-password-new"
          data-testid="new-password-input"
          label="Nova Senha"
          type={showNewPassword ? 'text' : 'password'}
          autoComplete="new-password"
          placeholder="Mínimo de 8 caracteres"
          required
          aria-invalid={Boolean(errors.newPassword)}
          error={errors.newPassword?.message}
          endAdornment={
            <PasswordVisibilityButton
              isVisible={showNewPassword}
              fieldLabel="nova senha"
              testId="toggle-new-password-visibility"
              onToggle={() => setShowNewPassword((prev) => !prev)}
            />
          }
          {...register('newPassword')}
        />

        <Input
          id="change-password-confirm"
          data-testid="confirm-new-password-input"
          label="Confirmar Nova Senha"
          type={showConfirmNewPassword ? 'text' : 'password'}
          autoComplete="new-password"
          placeholder="Repita a nova senha"
          required
          aria-invalid={Boolean(errors.confirmNewPassword)}
          error={errors.confirmNewPassword?.message}
          endAdornment={
            <PasswordVisibilityButton
              isVisible={showConfirmNewPassword}
              fieldLabel="confirmação da nova senha"
              testId="toggle-confirm-password-visibility"
              onToggle={() => setShowConfirmNewPassword((prev) => !prev)}
            />
          }
          {...register('confirmNewPassword')}
        />

        <div className="pt-xs flex justify-end">
          <Button
            type="submit"
            variant="primary"
            icon="lock_reset"
            data-testid="change-password-submit-button"
            disabled={isSubmitting}
          >
            {isSubmitting ? 'Atualizando...' : 'Atualizar Senha'}
          </Button>
        </div>
      </form>
    </div>
  );
}
