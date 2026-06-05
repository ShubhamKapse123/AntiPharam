import apiClient from './client';
import { User } from '../types';

interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  user: User;
}

export const authService = {
  login: async (credentials: any) => {
    const response = await apiClient.post<AuthResponse>('/auth/login', credentials);
    return response.data;
  },
  
  register: async (data: any) => {
    const response = await apiClient.post<AuthResponse>('/auth/register', data);
    return response.data;
  }
};
