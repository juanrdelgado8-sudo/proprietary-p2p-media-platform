Proprietary Mobile P2P Media Platform

Product Specification — Version 1

Project status: Initial specification
Repository: juanrdelgado8-sudo/proprietary-p2p-media-platform
Product name: To be determined
Initial platform: Android
Future platform: iOS

1. Product Vision

Develop an independently designed mobile application for discovering, organizing, streaming, downloading, and sharing authorized media and other files.

The platform will combine movie discovery with local and worldwide peer-to-peer file sharing. It will have its own branding, architecture, interface, and implementation.

2. Core Features

2.1 Movie Discovery

- Search and browse movies.
- Display movie posters and artwork where properly licensed.
- Show descriptions, release years, genres, ratings, cast, directors, and runtimes.
- Integrate IMDb identifiers and metadata through authorized access.
- Display related movies and recommendations.
- Distinguish catalog listings from movies actually available through network peers.

2.2 Newly Added Movies

A dedicated home-screen section named Newly Added Movies will display movies newly made available by users on our platform.

Each listing should include:

- Movie poster.
- Title and release year.
- Description and available ratings.
- Date and time first shared on the platform.
- Number of available sources.
- Current availability status.
- Authorized streaming and download options.

The section will update automatically, sort by platform-added date, support genre and year filters, and detect duplicates.

The theatrical release date must remain separate from the platform-added date.

2.3 Personal Media Library

- Organize personal media.
- Display downloaded files.
- Track active and completed transfers.
- Support user-selected storage locations.
- Never expose the entire phone library automatically.

2.4 Peer-to-Peer Sharing

The platform will support two connection types:

Local sharing

- Direct sharing between nearby devices.
- Evaluate Wi-Fi Direct and other supported Android connectivity options.

Worldwide sharing

- Connect users through the internet.
- Use direct peer connections when possible.
- Use encrypted relay connections when direct connections are unavailable.

User devices should be the primary sources of shared files. Large file transfers should not normally pass through the coordination backend.

2.5 Streaming and Downloads

- Stream authorized media from available peers.
- Download authorized files.
- Show transfer progress and remaining data.
- Support pause, resume, and cancel.
- Recover from interrupted connections where possible.
- Verify completed files using cryptographic hashes.

2.6 USB Flash Drives and External Storage

USB support is a core feature.

The application should:

- Detect compatible USB-C flash drives.
- Display drive name, capacity, available space, and connection status.
- Browse folders.
- Allow users to select USB storage as a download destination.
- Download directly to USB without first filling internal phone storage.
- Support external hard drives and SSDs where compatible.
- Support pause, resume, and cancel.
- Handle drive disconnection and transfer recovery.
- Verify completed downloads.
- Warn about insufficient storage.

Use Android Storage Access Framework and supported storage APIs.

FAT32 cannot store an individual file larger than 4 GB. exFAT or another supported filesystem is preferable for large media. NTFS support depends on device and Android implementation.

3. Home Screen

The proposed home screen includes:

1. Featured Movies
2. Newly Added Movies
3. Popular Movies
4. Recently Released
5. Browse by Genre
6. My Library
7. Active Transfers

Newly Added Movies and Active Transfers are core features.

4. Movie Metadata and Artwork

Use properly authorized metadata and artwork providers.

IMDb identifiers and information may be integrated subject to the applicable licensing terms. Poster artwork and photographs require appropriate image rights.

Create a provider-adapter system so metadata sources can be changed without rebuilding the entire application.

5. Security and Privacy

- Secure device identities.
- Authenticate peers.
- Encrypt network communications.
- Provide private sharing options.
- Require explicit user permission before sharing files.
- Allow users to block peers.
- Allow users to stop sharing at any time.
- Maintain appropriate transfer history.
- Never expose private files automatically.
- Never commit passwords, API keys, access tokens, or signing credentials to GitHub.

6. Content Authorization

The platform is intended for sharing:

- User-owned files.
- Public-domain works.
- Openly licensed works.
- Other content users are legally authorized to distribute.

A movie appearing in the discovery catalog does not mean a downloadable copy is available or authorized.

7. Technology Direction

Proposed Android technologies:

- Kotlin
- Jetpack Compose
- Room database
- Android Storage Access Framework
- Android Media3 for media playback
- Secure networking and peer-to-peer transport

Potential networking technologies and backend services will be evaluated before final selection.

8. Backend Architecture

The backend may provide:

- Device registration.
- Peer discovery.
- Search and metadata services.
- Movie availability information.
- Connection negotiation.
- Relay coordination.
- Service monitoring and abuse prevention.

Cloudflare Workers and PostgreSQL are candidates, not final decisions.

Large media files should normally transfer directly between peers.

9. Licensing and Ownership

- Develop original branding and implementation.
- Do not copy VIDMasta's proprietary code, branding, or assets.
- Consider Apache License 2.0 for components intentionally released as open source.
- Keep proprietary components separately licensed.
- Review third-party software licenses before distribution.

The GitHub repository is public. Do not put private credentials or sensitive information in it.

10. Business Model

Initial direction:

- Free core application.
- Optional paid features may be considered later.
- Hybrid public and private sharing.
- User-controlled participation and sharing permissions.

11. Development Roadmap

1. Finalize product requirements and architecture.
2. Establish Android project foundation and automated builds.
3. Build the interface and personal media library.
4. Implement local phone-to-phone sharing.
5. Implement worldwide peer-to-peer networking.
6. Integrate licensed movie metadata and artwork.
7. Build Newly Added Movies.
8. Implement streaming and downloading.
9. Implement direct-to-USB downloads.
10. Complete security, testing, and release preparation.

12. Decisions Still to Be Finalized

- Permanent product name.
- Logo and visual identity.
- Metadata and artwork providers.
- P2P networking implementation.
- Backend and database provider.
- Account and device identity system.
- Open-source versus proprietary boundaries.
- Future business and subscription options.

All major technical decisions will be documented before implementation.
