export interface User {
  id: number;
  username: string;
  email: string;
  role: string;
}

export interface Drug {
  id: number;
  drugCode: string;
  name: string;
  manufacturerId: string;
  category: string;
  description: string;
  unitPrice: number;
  requiresPrescription: boolean;
  status: 'ACTIVE' | 'DISCONTINUED';
}

export interface Inventory {
  id: number;
  drugId: number;
  batchNumber: string;
  quantity: number;
  expiryDate: string;
  location: string;
}

export interface OrderItem {
  id: number;
  drugId: number;
  quantity: number;
  unitPrice: number;
}

export interface Order {
  id: number;
  orderNo: string;
  patientId: string;
  status: string;
  items: OrderItem[];
  totalAmount: number;
  createdAt: string;
  updatedAt: string;
}

export interface SagaStep {
  id: number;
  orderId: number;
  stepName: string;
  stepOrder: number;
  status: 'PENDING' | 'STARTED' | 'COMPLETED' | 'FAILED' | 'COMPENSATING' | 'COMPENSATED';
  requestPayload: string;
  responsePayload: string;
  compensationData: string;
  errorMessage: string;
  startedAt: string;
  completedAt: string;
}

export interface Notification {
  id: number;
  orderId: string;
  type: string;
  subject: string;
  message: string;
  recipient: string;
  channel: string;
  sent: boolean;
  createdAt: string;
}
