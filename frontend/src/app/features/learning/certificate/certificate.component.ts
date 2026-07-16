import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { EnrollmentService } from '../../../core/services/enrollment.service';
import { Enrollment } from '../../../core/models/enrollment.model';

@Component({
  selector: 'app-certificate',
  standalone: true,
  imports: [CommonModule, RouterModule, MatCardModule, MatButtonModule, MatIconModule],
  templateUrl: './certificate.component.html',
  styleUrl: './certificate.component.scss'
})
export class CertificateComponent implements OnInit {
  enrollment: Enrollment | null = null;
  loading = true;
  downloading = false;
  errorMessage = '';

  constructor(private route: ActivatedRoute, private enrollmentService: EnrollmentService) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('enrollmentId'));
    this.enrollmentService.getEnrollment(id).subscribe({
      next: (enrollment) => { this.enrollment = enrollment; this.loading = false; },
      error: () => { this.loading = false; }
    });
  }

  download(): void {
    if (!this.enrollment) return;

    this.downloading = true;
    this.errorMessage = '';

    this.enrollmentService.downloadCertificate(this.enrollment.id).subscribe({
      next: (blob) => {
        this.downloading = false;
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `certificate-${this.enrollment!.courseTitle}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
      },
      error: (err) => {
        this.downloading = false;
        this.errorMessage = err?.error?.message || 'Certificate not available yet.';
      }
    });
  }
}
