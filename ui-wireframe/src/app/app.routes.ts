import { Routes } from '@angular/router';
import { FriendsComponent } from './pages/friends/friends.component';
import { LoginComponent } from "./pages/login/login.component";

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: '', component: FriendsComponent } ];
