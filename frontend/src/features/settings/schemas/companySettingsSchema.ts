import { z } from 'zod';
import { isValidCnpj, stripDigits } from '../utils/settingsMasks';

const emailSchema = z.email('E-mail inválido');

export const companySettingsSchema = z.object({
  companyName: z
    .string()
    .trim()
    .min(1, 'A razão social é obrigatória')
    .min(2, 'A razão social deve ter pelo menos 2 caracteres')
    .max(150, 'A razão social deve ter no máximo 150 caracteres'),
  tradeName: z
    .string()
    .trim()
    .min(1, 'O nome fantasia é obrigatório')
    .min(2, 'O nome fantasia deve ter pelo menos 2 caracteres')
    .max(150, 'O nome fantasia deve ter no máximo 150 caracteres'),
  cnpj: z
    .string()
    .trim()
    .min(1, 'O CNPJ é obrigatório')
    .refine((val) => isValidCnpj(val), 'CNPJ inválido'),
  stateRegistration: z
    .string()
    .trim()
    .max(30, 'A inscrição estadual deve ter no máximo 30 caracteres')
    .optional()
    .or(z.literal('')),
  phone: z
    .string()
    .trim()
    .min(1, 'O telefone/WhatsApp é obrigatório')
    .refine((val) => {
      const digits = stripDigits(val);
      return (digits.length === 10 || digits.length === 11) && /^[\d()\s-]+$/.test(val);
    }, 'Telefone com formato inválido'),
  email: z
    .string()
    .trim()
    .max(150, 'O e-mail deve ter no máximo 150 caracteres')
    .refine((val) => val === '' || emailSchema.safeParse(val).success, 'E-mail inválido')
    .optional()
    .or(z.literal('')),
  zipCode: z
    .string()
    .trim()
    .refine(
      (val) => val === '' || /^\d{5}-?\d{3}$/.test(val),
      'CEP inválido (use o formato 00000-000)'
    )
    .optional()
    .or(z.literal('')),
  address: z
    .string()
    .trim()
    .min(1, 'O endereço é obrigatório')
    .min(3, 'O endereço deve ter pelo menos 3 caracteres')
    .max(255, 'O endereço deve ter no máximo 255 caracteres'),
  cityState: z
    .string()
    .trim()
    .min(1, 'A cidade/UF é obrigatória')
    .min(3, 'A cidade/UF deve ter pelo menos 3 caracteres')
    .max(100, 'A cidade/UF deve ter no máximo 100 caracteres'),
});

export type CompanySettingsFormValues = z.infer<typeof companySettingsSchema>;