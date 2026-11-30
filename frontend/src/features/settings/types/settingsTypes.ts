export interface CompanySettings {
  id: string;
  companyName: string;
  tradeName: string;
  cnpj: string;
  stateRegistration?: string | null;
  phone: string;
  email?: string | null;
  zipCode?: string | null;
  address: string;
  cityState: string;
  updatedAt?: string | null;
}

export interface CompanySettingsRequest {
  companyName: string;
  tradeName: string;
  cnpj: string;
  stateRegistration?: string;
  phone: string;
  email?: string;
  zipCode?: string;
  address: string;
  cityState: string;
}