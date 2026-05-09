import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import { Patient } from '../../models/models';

@Component({
  selector: 'app-patients',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './patients.component.html',
  styleUrl: './patients.component.css'
})
export class PatientsComponent implements OnInit {

  patients: Patient[] = [];
  searchTerm = '';
  successMsg = '';
  errorMsg = '';

  form: Patient = { name: '', gender: '', age: 0, phoneNumber: '' };
  editMode = false;
  editingId?: number;

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.loadPatients(); }

  loadPatients(): void {
    this.api.getPatients().subscribe({
      next: res => this.patients = res.data,
      error: ()  => this.showError('Failed to load patients')
    });
  }

  onSearch(): void {
    if (!this.searchTerm.trim()) { this.loadPatients(); return; }
    this.api.searchPatients(this.searchTerm).subscribe({
      next: res => this.patients = res.data,
      error: ()  => this.showError('Search failed')
    });
  }

  onSubmit(f: NgForm): void {
    if (f.invalid) return;

    if (this.editMode && this.editingId) {
      this.api.updatePatient(this.editingId, this.form).subscribe({
        next: res => {
          this.showSuccess('Patient updated: ' + res.data.name);
          this.cancelEdit(f);
          this.loadPatients();
        },
        error: err => this.showError(err.error?.message || 'Update failed')
      });
    } else {
      this.api.createPatient(this.form).subscribe({
        next: res => {
          this.showSuccess('Patient registered: ' + res.data.name);
          this.resetForm(f);
          this.loadPatients();
        },
        error: err => this.showError(err.error?.message || 'Registration failed')
      });
    }
  }

  editPatient(p: Patient): void {
    this.editMode = true;
    this.editingId = p.id;
    this.form = { ...p };
  }

  cancelEdit(f: NgForm): void {
    this.editMode = false;
    this.editingId = undefined;
    this.resetForm(f);
  }

  deletePatient(id: number): void {
    if (!confirm('Delete this patient?')) return;
    this.api.deletePatient(id).subscribe({
      next: () => { this.showSuccess('Patient deleted'); this.loadPatients(); },
      error: ()  => this.showError('Delete failed')
    });
  }

  private resetForm(f: NgForm): void {
    f.resetForm();
    this.form = { name: '', gender: '', age: 0, phoneNumber: '' };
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