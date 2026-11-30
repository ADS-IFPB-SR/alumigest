import { api } from '@/lib/api';
import type { CompanySettings, CompanySettingsRequest } from '../types/settingsTypes';

export const settingsApi = {
  getCompanySettings: async (): Promise<CompanySettings> => {
    const { data } = await api.get<CompanySettings>('/settings/company');
    return data;
  },

  updateCompanySettings: async (
    payload: CompanySettingsRequest
  ): Promise<CompanySettings> => {
    const { data } = await api.put<CompanySettings>('/settings/company', payload);
    return data;
  },
};