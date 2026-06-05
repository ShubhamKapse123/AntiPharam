import apiClient from './client';
import { Order, SagaStep } from '../types';

export const orderService = {
  createOrder: async (orderRequest: any) => {
    const response = await apiClient.post<Order>('/orders', orderRequest);
    return response.data;
  },
  
  getOrders: async (patientId?: string) => {
    const url = patientId ? `/orders?patientId=${patientId}` : '/orders';
    const response = await apiClient.get<Order[]>(url);
    return response.data;
  },

  getOrderSagaSteps: async (orderId: number) => {
    const response = await apiClient.get<SagaStep[]>(`/orders/${orderId}/saga-steps`);
    return response.data;
  }
};
