import { Component } from '@angular/core';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-friends',
  standalone: true,
  imports: [ RouterModule ],
  templateUrl: './friends.component.html',
  styleUrl: './friends.component.css'
})
export class FriendsComponent {

}

@Component({
  selector: 'app-dm',
  templateUrl: './dm.component.html',
  styleUrls: ['./dm.component.css']
})
export class DmComponent {
  users = [
    { name: 'Koko' },
    { name: 'Nick' },
    { name: 'Lucy' },
    { name: 'Ashara' }
  ];

  selectedUser: any = null;
  messages: { sender: string, text: string }[] = [];
  newMessage = '';

  selectUser(user: any) {
    this.selectedUser = user;
    this.messages = []; // Load previous messages here in future
  }

  sendMessage() {
    if (this.newMessage.trim()) {
      this.messages.push({ sender: 'You', text: this.newMessage });
      this.newMessage = '';
    }
  }
}
