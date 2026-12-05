import { AxiosError } from 'axios';

export interface ApiValidationError {
  field?: string;
  message?: string;
}

export interface ApiErrorResponse {
  message?: string;
  error?: string;
  errors?: Record<string, string>;
  validationErrors?: ReadonlyArray<ApiValidationError>;
  status?: number;
}

interface AxiosLikeError {
  response?: {
    status?: number;
    data?: ApiErrorResponse;
  };
}

function isAxiosLikeError(error: unknown): error is AxiosLikeError {
  return Boolean(error && typeof error === 'object' && 'response' in error);
}

function getStatusFallbackMessage(status?: number): string | undefined {
  if (status === 404) return 'Recurso não encontrado.';
  if (status === 500) return 'Erro interno no servidor.';
  return undefined;
}

function extractValidationMessages(
  validationErrors?: ReadonlyArray<ApiValidationError>
): string | undefined {
  if (!Array.isArray(validationErrors) || validationErrors.length === 0) {
    return undefined;
  }
  const uniqueMessages = Array.from(
    new Set(
      validationErrors
        .map((item) => item.message?.trim())
        .filter((msg): msg is string => Boolean(msg))
    )
  );
  return uniqueMessages.length > 0 ? uniqueMessages.join('; ') : undefined;
}

function extractErrorMessageFromData(data: ApiErrorResponse): string | undefined {
  const validationSummary = extractValidationMessages(data.validationErrors);
  if (validationSummary) {
    return validationSummary;
  }
  if (data.errors && Object.keys(data.errors).length > 0) {
    const firstField = Object.keys(data.errors)[0];
    return data.errors[firstField];
  }
  return data.message || data.error;
}

function handleAxiosError(error: AxiosLikeError, defaultMessage: string): string {
  const data = error.response?.data;
  if (!data) {
    return getStatusFallbackMessage(error.response?.status) ?? defaultMessage;
  }
  return extractErrorMessageFromData(data) ?? defaultMessage;
}

export function parseApiError(error: unknown, defaultMessage = 'Ocorreu um erro na requisição'): string {
  if (error instanceof AxiosError || isAxiosLikeError(error)) {
    return handleAxiosError(error as AxiosLikeError, defaultMessage);
  }

  if (error instanceof Error) {
    return error.message || defaultMessage;
  }

  return defaultMessage;
}
