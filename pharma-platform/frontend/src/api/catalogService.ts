import apiClient from './client';
import { Drug, Inventory } from '../types';

interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export const catalogService = {
  getDrugs: async (page = 0, size = 10) => {
    const response = await apiClient.get<PageResponse<Drug>>(`/drugs?page=${page}&size=${size}`);
    return response.data;
  },
  
  getDrugInventory: async (drugId: number) => {
    const response = await apiClient.get<Inventory[]>(`/inventory/drug/${drugId}`);
    return response.data;
  }
};
