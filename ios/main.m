#import <UIKit/UIKit.h>
#import <Face/Face.h>

static UIColor *color(int c) {
    return [UIColor colorWithRed:(c>>16)/255. green:((c>>8)&255)/255. blue:(c&255)/255. alpha:1];
}

// Thin UIKit bridge for the iOS 27.1 hinge API and the Kotlin drawing interface.
@interface FaceView : UIView <FaceInk>
@property double degrees;
@property UIHingeStatus status;
@end
@implementation FaceView
- (instancetype)initWithFrame:(CGRect)frame {
    if ((self = [super initWithFrame:frame])) {
        self.backgroundColor = color(0x16161E);
        self.contentMode = UIViewContentModeRedraw;
        self.degrees = -1;
        __weak FaceView *weakView = self;
        [self addInteraction:[[UIHingeInteraction alloc] initWithUpdateHandler:^(UIHingeInteraction *sender, UIHingeInteractionUpdate *update) {
            FaceView *view = weakView;
            view.status = update.hinge.status;
            view.degrees = update.hinge ? update.hinge.angle * 180 / M_PI : -1;
            [view setNeedsDisplay];
        }]];
    }
    return self;
}
- (void)drawRect:(CGRect)rect {
    [FaceFoldie.shared drawInk:self width:self.bounds.size.width height:self.bounds.size.height degrees:self.degrees status:(int)self.status];
}
- (void)pillX:(double)x y:(double)y w:(double)w h:(double)h radius:(double)r rgb:(int32_t)rgb {
    [color(rgb) setFill];
    [[UIBezierPath bezierPathWithRoundedRect:CGRectMake(x,y,w,h) cornerRadius:r] fill];
}
- (void)labelText:(NSString *)text x:(double)x y:(double)y size:(double)s rgb:(int32_t)rgb bold:(BOOL)bold {
    NSDictionary *a = @{NSFontAttributeName:[UIFont systemFontOfSize:s weight:bold?UIFontWeightBold:UIFontWeightRegular],
                        NSForegroundColorAttributeName:color(rgb)};
    CGSize size = [text sizeWithAttributes:a];
    [text drawAtPoint:CGPointMake(x-size.width/2,y-size.height/2) withAttributes:a];
}
@end

@interface Scene : UIResponder <UIWindowSceneDelegate>
@property (nonatomic,strong) UIWindow *window;
@end
@implementation Scene
- (void)scene:(UIScene *)scene willConnectToSession:(UISceneSession *)session options:(UISceneConnectionOptions *)options {
    self.window = [[UIWindow alloc] initWithWindowScene:(UIWindowScene *)scene];
    UIViewController *root = [UIViewController new];
    root.view = [[FaceView alloc] initWithFrame:self.window.bounds];
    self.window.rootViewController = root;
    [self.window makeKeyAndVisible];
}
@end
@interface App : UIResponder <UIApplicationDelegate>
@end
@implementation App
@end
int main(int argc, char **argv) {
    @autoreleasepool { return UIApplicationMain(argc,argv,nil,NSStringFromClass(App.class)); }
}
