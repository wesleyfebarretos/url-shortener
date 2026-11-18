## Functional Requisites

- 20 milions writes per day
- retention policy of 5 years
- the url must be short as possible
- the application must compute metrics about access on each url like:
 - visitor counter
 - unique visitors - estimated
 - first and last accesses timestamp
 - access timestamps to build a chart to identity traffic spike
 - Geolocation access
 - Access Device
 - Web Browser
 - Operational System
 - Visitor's source site (Referer)
- the application also must provide an option to not generate metrics for the specific url,
this is a option to keep the URL cheapier and with no needed authentication
- the urls must offer some type of access control and security:
 - password protection
 - expiration
 - access limit
 - single usage
 - whitelist per cidr block or country
- personalizations:
 - Link with a scheduled starts, define when the link begins to work.
 - QR Code for each URL 
- Management and administration
  - Functionality	Description
  - Registration and login	Each user manages their own links.
  - Dashboard	Overview of links and statistics.
  - Edit destination	Change the original URL without altering the short code.
  - Deactivate link	Temporarily suspend a link.
  - Delete link	Permanently remove a link.
  - Favorites	Mark important links.
  - Tags and categories	Organize links by subject.
  - REST API	Allow link creation by other applications.
  - Rate limiting	Limit the number of links a user can create.

## Non Functional Requisites