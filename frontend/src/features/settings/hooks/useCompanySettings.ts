import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import toast from 'react-hot-toast';
import { parseApiError } from '@/utils/error';
import { settingsApi } from '../api/settingsApi';
import type { CompanySettingsRequest } from '../types/settingsTypes';

export const COMPANY_SETTINGS_QUERY_KEY = ['settings', 'company'] as const;

export function useCompanySettings() {
  return useQuery({
    queryKey: COMPANY_SETTINGS_QUERY_KEY,
    queryFn: ({ signal }) => settingsApi.getCompanySettings(signal),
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
        parseApiError(error, 'Não foi possível salvar os dados da empresa.')
      );
    },
  });
}