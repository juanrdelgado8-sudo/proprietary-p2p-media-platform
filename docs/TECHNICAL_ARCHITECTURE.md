# Proprietary Mobile P2P Media Platform
## Technical Architecture — Version 1

**Status:** Proposed architecture
**Initial platform:** Android
**Future platform:** iOS
**Repository:** juanrdelgado8-sudo/proprietary-p2p-media-platform

---

## 1. Architecture Overview

The application will use a modular architecture consisting of:

1. Android mobile application.
2. Peer-to-peer networking layer.
3. Backend coordination services.
4. Movie metadata and artwork providers.
5. Local media and transfer storage.
6. USB and external storage integration.

The system should prioritize direct peer-to-peer transfers. The backend coordinates connections and discovery but should not normally carry large media files.

## 2. Android Application

### Proposed Technology Stack

- Kotlin
- Jetpack Compose
- Android Jetpack libraries
- Room database
- Android Storage Access Framework
- Android Media3
- Coroutines and Flow
- HTTPS-based service communication

The application should use a modular structure separating interface code, business logic, storage, and network operations.

### Proposed Modules

- **app:** Application startup, navigation, dependency configuration.
- **core:** Shared models, utilities, security interfaces, error handling.
- **feature-home:** Featured Movies, Newly Added Movies, Popular Movies, Recently Released, genre browsing.
- **feature-search:** Movie search, file search, filters, search history.
- **feature-library:** Personal media library and saved items.
- **feature-transfers:** Downloads, uploads, progress, pause, resume, cancel.
- **feature-player:** Media playback and streaming controls.
- **feature-usb:** USB detection, destination selection, direct downloads, disconnect recovery.
- **data:** Room database, repositories, remote services, metadata adapters.
- **network:** Peer discovery, connection negotiation, secure communication, relay support.

Modules may be combined initially if necessary, while maintaining clear architectural boundaries.

## 3. Main Data Models

### Movie

- id
- title
- originalTitle
- releaseYear
- synopsis
- genres
- runtime
- contentRating
- director
- cast
- externalProviderIds
- posterReference
- artworkProvider
- metadataUpdatedAt

### SharedMedia

- id
- movieId, when applicable
- ownerDeviceId
- displayName
- fileSize
- fileFormat
- contentHash
- sharingVisibility
- authorizationStatus
- availabilityStatus
- firstPublishedAt
- lastSeenAt

### Peer

- deviceId
- publicIdentity
- connectionStatus
- supportedTransports
- lastSeenAt
- sharingPermissions

### Transfer

- transferId
- peerId
- mediaId
- direction
- destinationUri
- totalBytes
- transferredBytes
- transferStatus
- startedAt
- completedAt
- integrityStatus

### StorageDestination

- destinationId
- displayName
- storageType
- persistedUriPermission
- availableSpace
- connectionStatus
- filesystemInformation

## 4. Newly Added Movies System

Newly Added Movies is a platform-availability feature, not a theatrical release listing.

### Processing Workflow

1. A user selects a file for sharing.
2. The application verifies explicit sharing authorization.
3. The application calculates a content fingerprint.
4. Metadata is matched to an existing catalog entry where possible.
5. The sharing device publishes an availability announcement.
6. The backend records the announcement and platform-added timestamp.
7. Duplicate announcements update source availability rather than creating duplicate listings.
8. The catalog updates the Newly Added Movies feed.
9. The application displays current availability and source counts.

### Important Rules

- First platform-added time is separate from release date.
- A catalog record does not automatically mean a file is available.
- Source counts must represent currently valid availability announcements.
- Expired or disconnected sources must not be shown as active.
- Only authorized content may be offered for sharing.
- A movie with no available source must not display a working download or streaming option.

## 5. Peer-to-Peer Networking

### Local Network

Evaluate:

- Wi-Fi Direct.
- Android network discovery capabilities.
- Local network connection methods.

The selected implementation must support device discovery, authentication, secure transfer, and recovery after disconnection.

### Worldwide Network

The internet transport layer should support:

- Peer identity.
- Peer discovery.
- Direct connection attempts.
- NAT traversal where supported.
- Encrypted relay fallback.
- Connection timeout and retry.
- Transfer resumption where supported.

libp2p is a candidate for evaluation, not a mandatory final selection.

### Transfer Integrity

- Calculate a cryptographic hash for shared files.
- Verify completed downloads.
- Detect corrupted or incomplete data.
- Support resumable transfers where the transport and source permit it.

Use established cryptographic protocols and vetted libraries. Do not implement custom cryptography.

## 6. Backend Services

The backend should provide coordination rather than act as the primary media storage system.

### Service Responsibilities

**Account and Device Service**
- User accounts.
- Device registration.
- Device identity.
- Authentication.

**Peer Discovery Service**
- Online presence.
- Peer availability.
- Connection coordination.
- Expiration of stale announcements.

**Catalog Service**
- Movie metadata references.
- Search indexing.
- Newly Added Movies feed.
- Source availability information.

**Transfer Coordination Service**
- Connection negotiation.
- Relay coordination.
- Transfer authorization information.

**Safety and Moderation Service**
- User reports.
- Abuse prevention.
- Peer blocking support.
- Administrative moderation.

**Observability Service**
- Service health.
- Error monitoring.
- Limited operational telemetry.

Potential backend candidates include Cloudflare Workers and PostgreSQL. Final selection requires testing and cost evaluation.

## 7. Movie Metadata Providers

Use provider adapters so metadata sources can be replaced independently.

Each adapter should define:

- Search operation.
- Movie detail lookup.
- External identifier mapping.
- Metadata update operation.
- Artwork reference handling.
- Attribution and license requirements.

IMDb integration must use an authorized access method and comply with applicable terms.

Poster and image licensing must be evaluated separately from text metadata licensing.

The application must not assume that a metadata provider grants unrestricted rights to redistribute its artwork.

## 8. USB and External Storage Architecture

Use Android Storage Access Framework for user-selected USB folders and files.

### Download Workflow

1. User connects a compatible USB drive.
2. Application detects available storage access.
3. User selects the USB destination folder.
4. Application checks available storage when the provider exposes that information.
5. Transfer manager opens the selected destination.
6. Data is written directly to the destination.
7. Transfer progress is updated.
8. Completed data is verified.
9. The application reports success or failure.

### Important Requirements

- Do not require a complete intermediate internal-storage copy.
- Do not assume a USB device has a normal filesystem path.
- Use URI-based storage access.
- Handle permission revocation.
- Handle device disconnection.
- Preserve partial-transfer state when practical.
- Detect insufficient space when possible.
- Report filesystem and device compatibility limitations.

FAT32 has an individual file size limit of approximately 4 GB. Large media downloads require a compatible filesystem such as exFAT where supported.

## 9. Streaming Architecture

Use Android Media3 as the initial playback foundation.

The streaming system should support:

- Authorized peer media sources.
- Connection health monitoring.
- Buffering.
- Playback recovery.
- Source switching when possible.
- Clear error messages when a source becomes unavailable.

Streaming should not require downloading the entire file first.

The system must distinguish between streaming availability and download availability.

## 10. Database and Local Persistence

Room is the proposed local Android database.

Store:

- Movie catalog references.
- Personal library records.
- Transfer history.
- Peer information.
- User settings.
- Storage destination references.
- Cached metadata.

Do not store passwords or private cryptographic keys as ordinary database values.

Use appropriate Android security facilities for sensitive credentials and device identity material.

## 11. Security Architecture

Security requirements include:

- Authenticated devices.
- Encrypted communications.
- Secure session establishment.
- Peer authorization.
- Explicit sharing permissions.
- Private and public sharing controls.
- Peer blocking.
- Transfer integrity checks.
- Secure credential storage.
- Rate limiting and abuse prevention.

Use maintained cryptographic libraries and established protocols.

Never place API secrets, signing keys, passwords, or access tokens in the public GitHub repository.

## 12. Privacy and Data Management

The platform should collect only information necessary to operate its services.

Users should be able to:

- See what they are sharing.
- Stop sharing selected files.
- Change sharing visibility.
- Block other devices.
- Review transfer activity.
- Delete their account where supported.
- Understand what metadata is visible to other users.

Define data retention and deletion policies before public beta.

## 13. Build and Repository Organization

Proposed repository structure:

    proprietary-p2p-media-platform/
    ├── README.md
    ├── docs/
    │   ├── PROJECT_SPECIFICATION.md
    │   └── TECHNICAL_ARCHITECTURE.md
    ├── app/
    ├── core/
    ├── feature/
    ├── data/
    ├── network/
    ├── gradle/
    ├── build.gradle.kts
    ├── settings.gradle.kts
    └── .github/
        └── workflows/

The final Gradle structure will be established during the Android foundation phase.

Use GitHub Actions for automated builds and tests.

Build outputs should be downloadable as GitHub Actions artifacts or published releases when appropriate.

## 14. Testing Strategy

### Unit Testing
- Business logic.
- Metadata matching.
- Duplicate detection.
- Transfer state transitions.
- Storage destination handling.

### Integration Testing
- Backend communication.
- Peer discovery.
- Connection negotiation.
- Metadata provider adapters.
- Local database operations.

### Device Testing
- Galaxy S24+ compatibility.
- USB-C flash drive access.
- Large file transfers.
- Network interruption.
- Storage permission handling.
- Media playback.
- Background transfer behavior.

### Security Testing
- Authentication.
- Authorization.
- Encryption.
- Invalid peer requests.
- Malformed metadata.
- Unauthorized file access.
- Credential protection.

## 15. Implementation Sequence

**Phase 1 — Foundation**
- Android project.
- Gradle configuration.
- Automated GitHub Actions build.
- Basic application navigation.

**Phase 2 — User Interface**
- Home screen.
- Movie catalog interface.
- Search.
- Personal library.

**Phase 3 — Transfer Foundation**
- Transfer manager.
- Local storage downloads.
- Progress and cancellation.
- Integrity verification.

**Phase 4 — Local P2P**
- Nearby discovery.
- Device authentication.
- Direct local transfer.

**Phase 5 — Internet P2P**
- Peer discovery service.
- NAT traversal evaluation.
- Secure relay fallback.

**Phase 6 — Movie Discovery**
- Metadata provider integration.
- Licensed artwork.
- Newly Added Movies feed.
- Duplicate detection.

**Phase 7 — Media and USB**
- Streaming.
- Playback.
- Direct-to-USB downloads.
- External storage recovery.

**Phase 8 — Release Preparation**
- Security review.
- Privacy review.
- Compatibility testing.
- Documentation.
- Release packaging.

## 16. Decisions Requiring Technical Validation

Before final implementation, evaluate:

1. P2P transport and NAT traversal strategy.
2. Backend hosting and database.
3. Metadata and artwork providers.
4. Device identity and account model.
5. Content fingerprinting approach.
6. Android minimum SDK.
7. USB filesystem compatibility.
8. Relay operating costs.
9. Privacy and moderation requirements.
10. Proprietary and open-source licensing boundaries.

## 17. Architecture Principle

The platform must remain modular, secure, privacy-conscious, and independently maintainable.

The Android application should remain useful even when remote services are temporarily unavailable, wherever practical.

The backend coordinates the network. User devices provide the shared files. Users remain in control of their content and storage destinations.

All final technology choices must be documented and tested before they become permanent architectural dependencies.
