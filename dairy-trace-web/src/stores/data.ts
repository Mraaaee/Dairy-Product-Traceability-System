import { defineStore } from 'pinia'
import type { Alert, Complaint, ComplaintStatus, DeliveryUpdate, MilkSourceRecord, ProcessingBatch, SalesLink, TransportBatch, WarehouseRecord } from '../types'
import { apiRequest } from '../lib/api'

function pad2(v: number) {
  return String(v).padStart(2, '0')
}

function ymd() {
  const d = new Date()
  const y = d.getFullYear()
  const m = pad2(d.getMonth() + 1)
  const day = pad2(d.getDate())
  return `${y}${m}${day}`
}

function rand4() {
  return Math.random().toString(16).slice(2, 6).toUpperCase()
}

export const useDataStore = defineStore('data', {
  state: () => ({
    milkSources: [] as MilkSourceRecord[],
    transports: [] as TransportBatch[],
    processingBatches: [] as ProcessingBatch[],
    warehouses: [] as WarehouseRecord[],
    deliveries: [] as DeliveryUpdate[],
    salesLinks: [] as SalesLink[],
    complaints: [] as Complaint[],
    alerts: [] as Alert[],
    hydrated: false,
  }),
  getters: {
    getComplaintsByRef: (s) => (traceOrBatch: string) => s.complaints.filter((c) => c.traceOrBatch === traceOrBatch),
  },
  actions: {
    createBatchNo() {
      return `B${ymd()}-${rand4()}`
    },
    async hydrate() {
      if (this.hydrated) return
      this.hydrated = true
    },
    async loadMilkSources(limit = 50) {
      this.milkSources = await apiRequest<MilkSourceRecord[]>(`/api/farm/milk-sources?limit=${limit}`)
    },
    async addMilkSource(payload: { cowId: string; farmId: string; milkingTime: string; fat: number; protein: number; bacteria: number; qualified: boolean }) {
      const record = await apiRequest<MilkSourceRecord>('/api/farm/milk-sources', {
        method: 'POST',
        body: JSON.stringify(payload),
      })
      this.milkSources = [record, ...this.milkSources]
      return record
    },
    async loadTransports(limit = 50) {
      this.transports = await apiRequest<TransportBatch[]>(`/api/farm/transports?limit=${limit}`)
    },
    async addTransport(payload: { traceCode: string; coldChainTemp: number; vehicleInfo: string }) {
      const record = await apiRequest<TransportBatch>('/api/farm/transports', {
        method: 'POST',
        body: JSON.stringify(payload),
      })
      this.transports = [record, ...this.transports]
      return record
    },
    async loadProcessing(limit = 50) {
      this.processingBatches = await apiRequest<ProcessingBatch[]>(`/api/factory/processing?limit=${limit}`)
    },
    async addProcessing(payload: { batchNo: string; traceCodes: string[]; additives: string; microbeIndex: string; nutritionIndex: string }) {
      const record = await apiRequest<ProcessingBatch>('/api/factory/processing', {
        method: 'POST',
        body: JSON.stringify(payload),
      })
      this.processingBatches = [record, ...this.processingBatches]
      return record
    },
    async uploadProcessingReport(payload: { batchId: string; reportName?: string; microbeIndex?: string; nutritionIndex?: string }) {
      await apiRequest('/api/factory/quality', {
        method: 'POST',
        body: JSON.stringify(payload),
      })
      await this.loadProcessing()
    },
    async loadWarehouses(limit = 50) {
      this.warehouses = await apiRequest<WarehouseRecord[]>(`/api/logistics/warehouse?limit=${limit}`)
    },
    async addWarehouse(payload: { batchNo: string; temperature: number; humidity: number }) {
      const record = await apiRequest<WarehouseRecord>('/api/logistics/warehouse', {
        method: 'POST',
        body: JSON.stringify(payload),
      })
      this.warehouses = [record, ...this.warehouses]
      return record
    },
    async loadDeliveries(limit = 50) {
      this.deliveries = await apiRequest<DeliveryUpdate[]>(`/api/logistics/delivery?limit=${limit}`)
    },
    async addDelivery(payload: { batchNo: string; receiverInfo: string; geoInfo: string }) {
      const record = await apiRequest<DeliveryUpdate>('/api/logistics/delivery', {
        method: 'POST',
        body: JSON.stringify(payload),
      })
      this.deliveries = [record, ...this.deliveries]
      return record
    },
    async loadSalesLinks(limit = 50) {
      this.salesLinks = await apiRequest<SalesLink[]>(`/api/sales/link?limit=${limit}`)
    },
    async addSales(payload: { batchNo: string; shelfLocation: string; promotion: string }) {
      const record = await apiRequest<SalesLink>('/api/sales/link', {
        method: 'POST',
        body: JSON.stringify(payload),
      })
      this.salesLinks = [record, ...this.salesLinks]
      return record
    },
    async loadComplaints(limit = 50) {
      this.complaints = await apiRequest<Complaint[]>(`/api/admin/complaints?limit=${limit}`)
    },
    async createComplaint(payload: { traceOrBatch: string; content: string }) {
      const record = await apiRequest<Complaint>('/api/consumer/complaints', {
        method: 'POST',
        body: JSON.stringify(payload),
      })
      this.complaints = [record, ...this.complaints]
      return record
    },
    async listComplaintsByRef(ref: string) {
      return apiRequest<Complaint[]>(`/api/consumer/complaints?ref=${encodeURIComponent(ref)}`)
    },
    async updateComplaintStatus(id: string, status: ComplaintStatus) {
      const updated = await apiRequest<Complaint>(`/api/admin/complaints/${id}/status`, {
        method: 'POST',
        body: JSON.stringify({ status }),
      })
      const idx = this.complaints.findIndex((c) => c.id === id)
      if (idx >= 0) this.complaints.splice(idx, 1, updated)
      return updated
    },
    async loadAlerts(limit = 50) {
      this.alerts = await apiRequest<Alert[]>(`/api/admin/alerts?limit=${limit}`)
    },
    async resolveAlert(id: string) {
      const updated = await apiRequest<Alert>(`/api/admin/alerts/${id}/resolve`, { method: 'POST' })
      const idx = this.alerts.findIndex((a) => a.id === id)
      if (idx >= 0) this.alerts.splice(idx, 1, updated)
      return updated
    },
    async traceLifecycle(code: string) {
      return apiRequest<{ timeline: Array<{ time: number; title: string; detail: string }>; complaintList: Complaint[] }>(
        `/api/consumer/trace?code=${encodeURIComponent(code)}`,
      )
    },
  },
})
