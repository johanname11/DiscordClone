import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { FriendsComponent } from './pages/friends/friends.component';
import { LoginComponent } from "./pages/login/login.component";

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, FriendsComponent, LoginComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'ui-wireframe';
}
