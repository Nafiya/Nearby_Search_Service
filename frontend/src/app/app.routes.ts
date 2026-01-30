import { Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { SignupComponent } from './components/signup/signup.component';
import { NearbyPlacesComponent } from './components/nearby-places/nearby-places.component';
import { authGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'signup', component: SignupComponent },
  { path: 'nearby', component: NearbyPlacesComponent, canActivate: [authGuard] },
  { path: '**', redirectTo: '/login' }
];
