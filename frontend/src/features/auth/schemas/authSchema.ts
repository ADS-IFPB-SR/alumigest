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

/**
 * Schema de validação do formulário de alteração de senha (US-49.2).
 */
export const changePasswordSchema = z
  .object({
    currentPassword: z
      .string()
      .min(1, 'A senha atual é obrigatória')
      .max(72, 'A senha atual deve ter no máximo 72 caracteres')
      .refine((value) => value.trim().length > 0, 'A senha atual é obrigatória'),
    newPassword: z
      .string()
      .min(1, 'A nova senha é obrigatória')
      .refine((value) => value.trim().length > 0, 'A nova senha é obrigatória')
      .min(8, 'A nova senha deve ter no mínimo 8 caracteres')
      .max(72, 'A nova senha deve ter no máximo 72 caracteres'),
    confirmNewPassword: z
      .string()
      .min(1, 'A confirmação da nova senha é obrigatória')
      .max(72, 'A confirmação da nova senha deve ter no máximo 72 caracteres'),
  })
  .superRefine((data, ctx) => {
    if (
      data.currentPassword.length > 0 &&
      data.newPassword.length > 0 &&
      data.newPassword === data.currentPassword
    ) {
      ctx.addIssue({
        code: 'custom',
        path: ['newPassword'],
        message: 'A nova senha deve ser diferente da senha atual.',
      });
    }

    if (
      data.newPassword.length > 0 &&
      data.confirmNewPassword.length > 0 &&
      data.newPassword !== data.confirmNewPassword
    ) {
      ctx.addIssue({
        code: 'custom',
        path: ['confirmNewPassword'],
        message: 'A confirmação da nova senha não confere.',
      });
    }
  });

export type ChangePasswordFormValues = z.infer<typeof changePasswordSchema>;

