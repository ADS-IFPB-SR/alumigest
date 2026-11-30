export interface AuthUser {
  readonly id: string;
  readonly name: string;
  readonly email: string;
}

export interface LoginRequest {
  readonly email: string;
  readonly password: string;
}

export interface LoginResponse {
  readonly token: string;
  readonly tokenType: string;
  readonly expiresIn: number;
  readonly user: AuthUser;
}

