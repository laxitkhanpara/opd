// ─── Patient ───────────────────────────────────────────────────────────────

export interface Patient {
  id?: number;
  name: string;
  gender: string;
  age: number;
  phoneNumber: string;
  createdAt?: string;
}

// ─── Appointment ────────────────────────────────────────────────────────────

export interface Appointment {
  id?: number;
  patientId: number;
  patientName?: string;
  doctorName: string;
  appointmentDateTime: string;   // ISO string: "2025-06-01T10:00:00"
  status?: string;
  remarks?: string;
  createdAt?: string;
}

// ─── Consultation ───────────────────────────────────────────────────────────

export interface Consultation {
  id?: number;
  appointmentId: number;
  patientName?: string;
  doctorName?: string;
  appointmentDateTime?: string;
  bloodPressure?: string;
  heartRate?: string;
  doctorNotes: string;
  prescription?: string;
  isCompleted?: boolean;
  createdAt?: string;
}

// ─── Generic API Response wrapper ───────────────────────────────────────────

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}