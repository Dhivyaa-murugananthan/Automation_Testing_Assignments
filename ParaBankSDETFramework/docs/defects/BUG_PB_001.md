# BUG_PB_001 - Account Information Visible After Logout Using Browser Back

## Defect Details

| Field | Value |
|---|---|
| Defect ID | BUG_PB_001 |
| Module | Logout and Session Management |
| Category | Security / Information Exposure |
| Proposed Severity | High (S2) |
| Proposed Priority | High (P2) |
| Status | Open - Reproduced |
| Operating System | Windows 11 |
| Browser | Google Chrome 158 |
| Test Case ID | TC_LOGOUT_003 |
| Detection Method | Manual and Automated Testing |

## Preconditions

- A registered ParaBank customer account exists.
- The customer is logged in successfully.
- Account information is displayed on the Accounts Overview page.

## Steps to Reproduce

1. Log in using valid credentials.
2. Navigate to Accounts Overview.
3. Verify that account information is displayed.
4. Click Log Out.
5. Verify that the Customer Login form is displayed.
6. Press the browser Back button.
7. Observe the account information.

## Expected Result

Account information should not remain visible after logout, including when navigating through browser history.

## Actual Result

Previously displayed account information remains visible after pressing the browser Back button.

Refreshing the page prevents access to account information and displays an internal error message.

## Automated Test Evidence

- Test Class: LogoutTest.java
- Test Method: verifyBrowserBackAfterLogout()
- Expected Visibility: false
- Actual Visibility: true
- Execution Status: FAILED

AssertionError:
BUG_PB_001: Account information remains visible after browser Back
expected [false] but found [true]

## Impact

Previously viewed account information may be exposed to another person using the same browser after the customer logs out.

## Suspected Root Cause

Browser cache or back-forward cache restoration may retain previously rendered account information.

The exact root cause has not been verified.

## Additional Observations

- Direct URL access after logout is blocked.
- Refreshing the page after browser Back blocks account access.
- Re-login after logout succeeds.
- Complete server-side session invalidation has not been independently verified.

## Recommended Fix

Review cache-control policies for authenticated pages and ensure restored pages revalidate authentication state before displaying sensitive information.

## Retest Status

Pending application fix.
