import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse, Patient, Appointment, Consultation } from '../models/models';

/**
 * Central API Service
 * All HTTP calls go through this single service.
 */
@Injectable({ providedIn: 'root' })
export class ApiService {

  private readonly BASE_URL = 'http://localhost:8080';

  constructor(private http: HttpClient) {}

  // ─── Patients ─────────────────────────────────────────────────────────────

  getPatients(): Observable<ApiResponse<Patient[]>> {
    return this.http.get<ApiResponse<Patient[]>>(`${this.BASE_URL}/patients`);
  }

  getPatientById(id: number): Observable<ApiResponse<Patient>> {
    return this.http.get<ApiResponse<Patient>>(`${this.BASE_URL}/patients/${id}`);
  }

  searchPatients(term: string): Observable<ApiResponse<Patient[]>> {
    const params = new HttpParams().set('term', term);
    return this.http.get<ApiResponse<Patient[]>>(`${this.BASE_URL}/patients/search`, { params });
  }

  createPatient(patient: Patient): Observable<ApiResponse<Patient>> {
    return this.http.post<ApiResponse<Patient>>(`${this.BASE_URL}/patients`, patient);
  }

  updatePatient(id: number, patient: Patient): Observable<ApiResponse<Patient>> {
    return this.http.put<ApiResponse<Patient>>(`${this.BASE_URL}/patients/${id}`, patient);
  }

  deletePatient(id: number): Observable<ApiResponse<null>> {
    return this.http.delete<ApiResponse<null>>(`${this.BASE_URL}/patients/${id}`);
  }

  // ─── Appointments ─────────────────────────────────────────────────────────

  getAppointments(): Observable<ApiResponse<Appointment[]>> {
    return this.http.get<ApiResponse<Appointment[]>>(`${this.BASE_URL}/appointments`);
  }

  getAppointmentById(id: number): Observable<ApiResponse<Appointment>> {
    return this.http.get<ApiResponse<Appointment>>(`${this.BASE_URL}/appointments/${id}`);
  }

  getTodayAppointments(): Observable<ApiResponse<Appointment[]>> {
    return this.http.get<ApiResponse<Appointment[]>>(`${this.BASE_URL}/appointments/today`);
  }

  getAppointmentsByPatient(patientId: number): Observable<ApiResponse<Appointment[]>> {
    return this.http.get<ApiResponse<Appointment[]>>(`${this.BASE_URL}/appointments/patient/${patientId}`);
  }

  createAppointment(appt: Appointment): Observable<ApiResponse<Appointment>> {
    return this.http.post<ApiResponse<Appointment>>(`${this.BASE_URL}/appointments`, appt);
  }

  updateAppointment(id: number, appt: Appointment): Observable<ApiResponse<Appointment>> {
    return this.http.put<ApiResponse<Appointment>>(`${this.BASE_URL}/appointments/${id}`, appt);
  }

  cancelAppointment(id: number): Observable<ApiResponse<null>> {
    return this.http.patch<ApiResponse<null>>(`${this.BASE_URL}/appointments/${id}/cancel`, {});
  }

  deleteAppointment(id: number): Observable<ApiResponse<null>> {
    return this.http.delete<ApiResponse<null>>(`${this.BASE_URL}/appointments/${id}`);
  }

  // ─── Consultations ────────────────────────────────────────────────────────

  getConsultations(): Observable<ApiResponse<Consultation[]>> {
    return this.http.get<ApiResponse<Consultation[]>>(`${this.BASE_URL}/consultations`);
  }

  getConsultationById(id: number): Observable<ApiResponse<Consultation>> {
    return this.http.get<ApiResponse<Consultation>>(`${this.BASE_URL}/consultations/${id}`);
  }

  getConsultationByAppointment(appointmentId: number): Observable<ApiResponse<Consultation>> {
    return this.http.get<ApiResponse<Consultation>>(`${this.BASE_URL}/consultations/appointment/${appointmentId}`);
  }

  getConsultationsByPatient(patientId: number): Observable<ApiResponse<Consultation[]>> {
    return this.http.get<ApiResponse<Consultation[]>>(`${this.BASE_URL}/consultations/patient/${patientId}`);
  }

  getCompletedConsultationsByPatient(patientId: number): Observable<ApiResponse<Consultation[]>> {
    return this.http.get<ApiResponse<Consultation[]>>(`${this.BASE_URL}/consultations/patient/${patientId}/completed`);
  }

  createConsultation(c: Consultation): Observable<ApiResponse<Consultation>> {
    return this.http.post<ApiResponse<Consultation>>(`${this.BASE_URL}/consultations`, c);
  }

  updateConsultation(id: number, c: Consultation): Observable<ApiResponse<Consultation>> {
    return this.http.put<ApiResponse<Consultation>>(`${this.BASE_URL}/consultations/${id}`, c);
  }

  markConsultationComplete(id: number): Observable<ApiResponse<Consultation>> {
    return this.http.patch<ApiResponse<Consultation>>(`${this.BASE_URL}/consultations/${id}/complete`, {});
  }

  deleteConsultation(id: number): Observable<ApiResponse<null>> {
    return this.http.delete<ApiResponse<null>>(`${this.BASE_URL}/consultations/${id}`);
  }
}