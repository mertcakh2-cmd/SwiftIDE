#import <Foundation/Foundation.h>

@interface SwiftIDEInterop : NSObject
- (NSString *)message;
@end

@implementation SwiftIDEInterop
- (NSString *)message {
    return @"Objective-C interoperability sample";
}
@end
