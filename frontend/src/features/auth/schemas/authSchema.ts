import { z } from 'zod';

/**
 * Schema de validação do formulário de login alinhado às restrições de `LoginRequest` do backend.
 */
export const loginSchema = z.object({
  email: z
    .string()
    .trim()
    .min(1, 'O e-mail é obrigatório')
    .max(150, 'O e-mail deve ter no máximo 150 caracteres')
    .pipe(z.email('Informe um e-mail válido')),
  password: z
    .string()
    .min(1, 'A senha é obrigatória')
    .max(72, 'A senha deve ter no máximo 72 caracteres')
    .refine((value) => value.trim().length > 0, 'A senha é obrigatória'),
});

export type LoginFormValues = z.infer<typeof loginSchema>;

