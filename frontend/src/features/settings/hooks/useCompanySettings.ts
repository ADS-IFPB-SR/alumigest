import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import type { AxiosError } from 'axios';
import toast from 'react-hot-toast';
import { settingsApi } from '../api/settingsApi';
import type { CompanySettingsRequest } from '../types/settingsTypes';

export const COMPANY_SETTINGS_QUERY_KEY = ['settings', 'company'] as const;

interface ApiValidationError {
  field?: string;
  message?: string;
}

interface ApiErrorPayload {
  message?: string;
  error?: string;
  validationErrors?: ApiValidationError[];
}

function extractApiError(error: unknown, fallback: string): string {
  if (error && typeof error === 'object' && 'response' in error) {
    const axiosErr = error as AxiosError<ApiErrorPayload>;
    const firstValidation = axiosErr.response?.data?.validationErrors?.[0]?.message;
    return (
      firstValidation ||
      axiosErr.response?.data?.message ||
      axiosErr.response?.data?.error ||
      fallback
    );
  }
  return fallback;
}

export function useCompanySettings() {
  return useQuery({
    queryKey: COMPANY_SETTINGS_QUERY_KEY,
    queryFn: settingsApi.getCompanySettings,
  });
}

export function useUpdateCompanySettings() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (payload: CompanySettingsRequest) =>
      settingsApi.updateCompanySettings(payload),
    onSuccess: (updated) => {
      queryClient.setQueryData(COMPANY_SETTINGS_QUERY_KEY, updated);
      toast.success('Dados da empresa atualizados com sucesso!');
    },
    onError: (error: unknown) => {
      toast.error(
        extractApiError(error, 'Não foi possível salvar os dados da empresa.')
      );
    },
  });
}