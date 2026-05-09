import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import { Consultation, Patient, Appointment } from '../../models/models';

/**
 * Consultations Page
 * Handles: Enter vitals + notes, Mark complete, View patient history
 */
@Component({
  selector: 'app-consultations',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './consultations.component.html'
})
export class ConsultationsComponent implements OnInit {

  // For "Add Consultation" form
  appointments: Appointment[] = [];
  patients: Patient[] = [];

  // For "View History" panel
  consultations: Consultation[] = [];
  selectedPatientId: number = 0;

  successMsg = '';
  errorMsg = '';

  form: Consultation = {
    appointmentId: 0,
    bloodPressure: '',
    heartRate: '',
    doctorNotes: '',
    prescription: '',
    isCompleted: false
  };

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.loadPatients();
    this.loadAppointments();
  }

  loadPatients(): void {
    this.api.getPatients().subscribe({
      next: res => this.patients = res.data,
      error: ()  => {}
    });
  }

  loadAppointments(): void {
    // Show only SCHEDULED appointments in the dropdown
    this.api.getAppointments().subscribe({
      next: res => {
        this.appointments = res.data.filter(a => a.status === 'SCHEDULED');
      },
      error: () => {}
    });
  }

  onSubmit(f: NgForm): void {
    if (f.invalid) return;

    this.api.createConsultation(this.form).subscribe({
      next: () => {
        this.showSuccess('Consultation saved successfully');
        this.resetForm(f);
        this.loadAppointments();         // refresh – completed ones drop off
        if (this.selectedPatientId) this.loadHistory();
      },
      error: err => this.showError(err.error?.message || 'Save failed')
    });
  }

  loadHistory(): void {
    if (!this.selectedPatientId) return;
    this.api.getConsultationsByPatient(this.selectedPatientId).subscribe({
      next: res => this.consultations = res.data,
      error: ()  => this.showError('Failed to load history')
    });
  }

  markComplete(id: number): void {
    this.api.markConsultationComplete(id).subscribe({
      next: () => {
        this.showSuccess('Marked as complete');
        this.loadHistory();
        this.loadAppointments();
      },
      error: () => this.showError('Failed to mark complete')
    });
  }

  deleteConsultation(id: number): void {
    if (!confirm('Delete this consultation?')) return;
    this.api.deleteConsultation(id).subscribe({
      next: () => { this.showSuccess('Consultation deleted'); this.loadHistory(); },
      error: ()  => this.showError('Delete failed')
    });
  }

  private resetForm(f: NgForm): void {
    f.resetForm();
    this.form = {
      appointmentId: 0, bloodPressure: '',
      heartRate: '', doctorNotes: '',
      prescription: '', isCompleted: false
    };
  }

  private showSuccess(msg: string): void {
    this.successMsg = msg; this.errorMsg = '';
    setTimeout(() => this.successMsg = '', 3000);
  }

  private showError(msg: string): void {
    this.errorMsg = msg; this.successMsg = '';
    setTimeout(() => this.errorMsg = '', 4000);
  }
}