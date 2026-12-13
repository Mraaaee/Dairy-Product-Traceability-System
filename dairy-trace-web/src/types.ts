export type Role = 'farm' | 'factory' | 'logistics' | 'sales' | 'consumer' | 'admin'

export type User = {
  id: string
  email: string
  phone?: string
  password?: string
  role: Role
  enterprise?: {
    name: string
    licenseName?: string
  }
  createdAt: number
}

export type Session = {
  token: string
  userId: string
  expiresAt: number
}

export type MilkSourceRecord = {
  id: string
  cowId: string
  milkingTime: string
  farmId: string
  fat: number
  protein: number
  bacteria: number
  qualified: boolean
  traceCode: string
  createdAt: number
}

export type TransportBatch = {
  id: string
  traceCode: string
  coldChainTemp: number
  vehicleInfo: string
  createdAt: number
}

export type ProcessingBatch = {
  id: string
  batchNo: string
  traceCodes: string[]
  additives: string
  microbeIndex: string
  nutritionIndex: string
  reportName?: string
  createdAt: number
}

export type WarehouseRecord = {
  id: string
  batchNo: string
  temperature: number
  humidity: number
  createdAt: number
}

export type DeliveryUpdate = {
  id: string
  batchNo: string
  receiverInfo: string
  geoInfo: string
  createdAt: number
}

export type SalesLink = {
  id: string
  batchNo: string
  shelfLocation: string
  promotion: string
  createdAt: number
}

export type ComplaintStatus = '待处理' | '处理中' | '已解决'

export type Complaint = {
  id: string
  traceOrBatch: string
  content: string
  status: ComplaintStatus
  createdAt: number
  updatedAt: number
}

export type Alert = {
  id: string
  type: '原奶不合格' | '运输温度异常' | '仓储环境异常'
  ref: string
  message: string
  createdAt: number
  resolved: boolean
}
