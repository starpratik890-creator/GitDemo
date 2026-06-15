Feature: Application Login

Scenario: Admin Page default login

Given User is on NetBanking landing page
When User login into application with admin and password admin
Then Home Page is displayed
And Cards are displayed

#Resuable

Scenario: User Page default login

Given User is on NetBanking landing page
When User login into application with "vikas" and password "0953"
Then Home Page is displayed
And Cards are displayed

Scenario Outline:: User Page default login

Given User is on NetBanking landing page
When User login into application with <Username> and password "<Password>" 
Then Home Page is displayed
And Cards are displayed

Examples:

  | Username | | Password |
  | Gaurav   | | 12345    |
  | Pratik   | |  4567    | 
 

