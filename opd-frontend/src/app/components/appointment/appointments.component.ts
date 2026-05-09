import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import { Appointment, Patient } from '../../models/models';

/**
 * Appointments Page
 * Handles: Book appointment, List all / today's appointments, Cancel
 */
@Component({
  selector: 'app-appointments',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './appointments.component.html'
})
export class AppointmentsComponent implements OnInit {

  appointments: Appointment[] = [];
  patients: Patient[] = [];
  showTodayOnly = false;
  successMsg = '';
  errorMsg = '';

  form: Appointment = {
    patientId: 0,
    doctorName: '',
    appointmentDateTime: '',
    remarks: ''
  };

  // Preset doctor list for demo convenience
  doctors = ['Dr. Sharma', 'Dr. Patel', 'Dr. Mehta', 'Dr. Khan', 'Dr. Iyer'];

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.loadAppointments();
    this.loadPatients();
  }

  loadAppointments(): void {
    const req = this.showTodayOnly
      ? this.api.getTodayAppointments()
      : this.api.getAppointments();

    req.subscribe({
      next: res => this.appointments = res.data,
      error: ()  => this.showError('Failed to load appointments')
    });
  }

  loadPatients(): void {
    this.api.getPatients().subscribe({
      next: res => this.patients = res.data,
      error: ()  => {}
    });
  }

  onSubmit(f: NgForm): void {
    if (f.invalid) return;

    // Ensure the date format includes seconds (YYYY-MM-DDTHH:mm:ss)
    // HTML datetime-local usually gives YYYY-MM-DDTHH:mm
    const payload = { ...this.form };
    if (payload.appointmentDateTime && payload.appointmentDateTime.length === 16) {
      payload.appointmentDateTime += ':00';
    }
    payload.patientId = Number(payload.patientId);

    this.api.createAppointment(payload).subscribe({
      next: () => {
        this.showSuccess('Appointment booked successfully');
        this.resetForm(f);
        this.loadAppointments();
      },
      error: err => this.showError(err.error?.message || 'Booking failed')
    });
  }

  cancelAppointment(id: number): void {
    if (!confirm('Cancel this appointment?')) return;
    this.api.cancelAppointment(id).subscribe({
      next: () => { this.showSuccess('Appointment cancelled'); this.loadAppointments(); },
      error: ()  => this.showError('Cancel failed')
    });
  }

  deleteAppointment(id: number): void {
    if (!confirm('Delete this appointment?')) return;
    this.api.deleteAppointment(id).subscribe({
      next: () => { this.showSuccess('Appointment deleted'); this.loadAppointments(); },
      error: ()  => this.showError('Delete failed')
    });
  }

  toggleTodayFilter(): void {
    this.showTodayOnly = !this.showTodayOnly;
    this.loadAppointments();
  }

  statusBadgeClass(status: string): string {
    const map: Record<string, string> = {
      SCHEDULED: 'bg-primary',
      COMPLETED: 'bg-success',
      CANCELLED: 'bg-danger'
    };
    return map[status] ?? 'bg-secondary';
  }

  private resetForm(f: NgForm): void {
    f.resetForm();
    this.form = { patientId: 0, doctorName: '', appointmentDateTime: '', remarks: '' };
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